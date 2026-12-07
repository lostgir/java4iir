package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.config.ApplicationContext;
import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Facture;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.PaiementRequestDTO;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.RendezVousRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.service.api.AuthService;
import ma.dental_ops.service.api.CaisseService;
import ma.dental_ops.service.api.ChargeService;
import ma.dental_ops.service.api.DashboardService;
import ma.dental_ops.service.api.FacturationService;
import ma.dental_ops.service.api.FileAttenteService;
import ma.dental_ops.service.api.PatientService;
import ma.dental_ops.service.api.RendezVousService;
import ma.dental_ops.service.api.UtilisateurService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * SCRUM-98 : campagne de tests BF / BNF de bout en bout (services réels + MySQL).
 * À exécuter uniquement dans la base jetable campagne_test (schema.sql puis seed.sql).
 */
public class CampagneBfBnfIT extends TestCase {

    private static final long MEDECIN_ID = 1L;

    private final ApplicationContext context = ApplicationContext.getInstance();
    private final PatientService patients = context.getBean(PatientService.class);
    private final RendezVousService rendezVous = context.getBean(RendezVousService.class);
    private final CaisseService caisse = context.getBean(CaisseService.class);
    private final String nom = "Campagne" + System.nanoTime();

    @Override
    protected void setUp() throws Exception {
        try (Connection cn = context.getBean(JdbcConnectionFactory.class).createConnection()) {
            if (!"campagne_test".equals(cn.getCatalog())) {
                throw new IllegalStateException("Test réservé à la base jetable campagne_test.");
            }
        }
        connecter(StatutUtilisateur.SECRETAIRE);
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    // ----- US-02 / US-03 : patients et dossier -----

    public void testUS02CreationPatientAvecSonDossier() throws Exception {
        long id = creerPatient();
        assertEquals(1, compter("SELECT COUNT(*) FROM dossier_medical WHERE patient_id=" + id));
    }

    public void testBNF03EchecDuDossierAnnuleAussiLePatient() throws Exception {
        ResponseDTO<PatientSecretariatDTO> reponse = patients.creerPatientAvecDossier(demande(999_999L));
        assertFalse(reponse.succes());
        assertEquals("Rollback attendu", 0, compter("SELECT COUNT(*) FROM patient WHERE nom='" + nom + "'"));
    }

    public void testUS03RechercheModificationEtArchivage() {
        long id = creerPatient();
        assertEquals(1, patients.rechercherPatients(nom, 0, 25).totalItems());

        PatientRequestDTO modification = demande(null);
        modification.setId(id);
        modification.setTelephone("0611111111");
        assertTrue(patients.modifierPatient(modification).succes());
        assertEquals("0611111111", patients.getPatientPourSecretariat(id).getTelephone());

        assertTrue(patients.archiverPatient(id, true).succes());
        assertTrue(patients.getPatientPourSecretariat(id).isArchive());
        assertFalse("Un patient archivé n'est pas modifiable", patients.modifierPatient(modification).succes());
    }

    // ----- US-05 / CA-18 : rendez-vous sans chevauchement -----

    public void testUS05ChevauchementRefusePuisCreneauLibereParAnnulation() throws Exception {
        long id = creerPatient();
        LocalDate jour = jourLibre();
        var premier = rendezVous.planifierRdv(new RendezVousRequestDTO(id, jour, LocalTime.of(10, 0)));
        assertTrue(premier.message(), premier.succes());
        assertFalse(rendezVous.planifierRdv(new RendezVousRequestDTO(id, jour, LocalTime.of(10, 0))).succes());
        assertTrue(rendezVous.planifierRdv(new RendezVousRequestDTO(id, jour, LocalTime.of(10, 30))).succes());

        long rdvId = rendezVous.getAgenda(jour).getFirst().rendezVousId();
        assertTrue(rendezVous.annulerRdv(rdvId).succes());
        assertTrue(rendezVous.planifierRdv(new RendezVousRequestDTO(id, jour, LocalTime.of(10, 0))).succes());
    }

    // ----- US-14 / BF-31 / CA-31 : caisse et situation financière -----

    public void testBF31Facture850Paiement300Reste550PuisSolde() throws Exception {
        long patientId = creerPatient();
        long factureId = factureValideeDe850(patientId);

        assertFalse("Paiement supérieur au reste", payer(factureId, "850.01").succes());
        assertTrue(payer(factureId, "300").succes());
        SituationFinanciereDTO situation = caisse.getSituationFinanciere(patientId).data();
        assertMontant("850", situation.getTotalFacture());
        assertMontant("300", situation.getTotalPaye());
        assertMontant("550", situation.getResteAPayer());

        assertTrue(payer(factureId, "550").succes());
        situation = caisse.getSituationFinanciere(patientId).data();
        assertMontant("0", situation.getResteAPayer());
        assertEquals("PAYEE", situation.getFactures().getFirst().getStatut());
        assertFalse("Facture déjà réglée", payer(factureId, "1").succes());
    }

    public void testPV07LeMedecinConsulteMaisNEncaissePas() throws Exception {
        long patientId = creerPatient();
        long factureId = factureValideeDe850(patientId);
        connecter(StatutUtilisateur.MEDECIN);
        assertTrue(caisse.getSituationFinanciere(patientId).succes());
        assertFalse(payer(factureId, "300").succes());
        assertEquals(0, compter("SELECT COUNT(*) FROM paiement WHERE facture_id=" + factureId));
    }

    // ----- CA-01 : connexion avec les comptes du seed -----

    public void testCA01ComptesActifsAcceptesCompteInactifRefuse() {
        AuthService auth = context.getBean(AuthService.class);
        assertNotNull(auth.login("medecin", "Medecin123!"));
        assertNotNull(auth.login("secretaire", "Secretaire123!"));
        refuse("compte inactif", () -> auth.login("inactif", "Inactif123!"));
        refuse("mauvais mot de passe", () -> auth.login("medecin", "faux"));
    }

    // ----- BNF-01 : le service refuse lui-même une action non autorisée -----

    public void testBNF01CaisseEtFacturationSansSession() {
        Session.getInstance().deconnecter();
        assertFalse(caisse.getSituationFinanciere(1L).succes());
        accesRefuse(() -> context.getBean(FacturationService.class).lister());
    }

    public void testBNF01LaSecretaireNOuvrePasLeDossierMedical() {
        accesRefuse(() -> patients.getDossierPourMedecin(1L));
    }

    public void testBNF01PatientsSansSession() {
        Session.getInstance().deconnecter();
        accesRefuse(() -> patients.rechercherPatients("", 0, 25));
    }

    public void testBNF01RendezVousSansSession() {
        Session.getInstance().deconnecter();
        accesRefuse(() -> rendezVous.getAgenda(LocalDate.now()));
    }

    public void testBNF01FileAttenteSansSession() {
        Session.getInstance().deconnecter();
        accesRefuse(() -> context.getBean(FileAttenteService.class).getFileAttente(LocalDate.now()));
    }

    public void testBNF01TableauDeBordSansSession() {
        Session.getInstance().deconnecter();
        accesRefuse(() -> context.getBean(DashboardService.class).getNombreRendezVousDuJour());
    }

    public void testBNF01LaSecretaireNeLitPasLesCharges() {
        accesRefuse(() -> context.getBean(ChargeService.class).getAllCharges());
    }

    public void testBNF01ListeDesUtilisateursSansSession() {
        Session.getInstance().deconnecter();
        accesRefuse(() -> context.getBean(UtilisateurService.class).findAll());
    }

    // ----- outils -----

    private static void connecter(StatutUtilisateur role) {
        Session.getInstance().connecter(Utilisateur.builder()
                .idUtilisateur(role == StatutUtilisateur.MEDECIN ? MEDECIN_ID : 2L)
                .statutUtilisateur(role).actif(true).build());
    }

    private PatientRequestDTO demande(Long medecinId) {
        return PatientRequestDTO.builder().nom(nom).prenom("Test").telephone("0600000000").medecinId(medecinId).build();
    }

    private long creerPatient() {
        ResponseDTO<PatientSecretariatDTO> reponse = patients.creerPatientAvecDossier(demande(MEDECIN_ID));
        assertTrue(reponse.message(), reponse.succes());
        return reponse.data().getId();
    }

    /** Premier jour à venir sans aucun rendez-vous. */
    private LocalDate jourLibre() {
        LocalDate jour = LocalDate.now().plusDays(30);
        while (!rendezVous.getAgenda(jour).isEmpty()) {
            jour = jour.plusDays(1);
        }
        return jour;
    }

    /** Consultation validée avec deux actes (400 + 450), facturée puis validée par le vrai service. */
    private long factureValideeDe850(long patientId) throws Exception {
        long rdv = inserer("INSERT INTO rendez_vous (patient_id,date_rendez_vous,heure_rendez_vous)"
                + " VALUES (" + patientId + ",CURRENT_DATE,'09:00')");
        long consultation = inserer("INSERT INTO consultation (rendez_vous_id,date_consultation,statut)"
                + " VALUES (" + rdv + ",CURRENT_DATE,'VALIDEE')");
        inserer("INSERT INTO consultation_acte (consultation_id,acte_id,quantite,prix_applique)"
                + " VALUES (" + consultation + ",1,1,400),(" + consultation + ",2,1,450)");
        FacturationService facturation = context.getBean(FacturationService.class);
        Facture facture = facturation.generer(consultation);
        return facturation.valider(facture.id()).id();
    }

    private ResponseDTO<FactureDTO> payer(long factureId, String montant) {
        return caisse.encaisserPaiement(new PaiementRequestDTO(factureId, new BigDecimal(montant), "ESPECES"));
    }

    private static void assertMontant(String attendu, BigDecimal obtenu) {
        assertEquals("Attendu " + attendu + ", obtenu " + obtenu, 0, new BigDecimal(attendu).compareTo(obtenu));
    }

    private static void refuse(String cas, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException attendu) {
            return;
        }
        fail("Refus attendu : " + cas);
    }

    private static void accesRefuse(Runnable action) {
        try {
            action.run();
        } catch (AccesRefuseException attendu) {
            return;
        }
        fail("BNF-01 : le service a répondu sans vérifier le droit.");
    }

    private long inserer(String sql) throws Exception {
        try (Connection cn = context.getBean(JdbcConnectionFactory.class).createConnection();
             Statement s = cn.createStatement()) {
            s.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet rs = s.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private int compter(String sql) throws Exception {
        try (Connection cn = context.getBean(JdbcConnectionFactory.class).createConnection();
             Statement s = cn.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
