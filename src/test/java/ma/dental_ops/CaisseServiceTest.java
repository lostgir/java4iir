package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.CaisseJourDTO;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.FactureRequestDTO;
import ma.dental_ops.dto.LigneFactureDTO;
import ma.dental_ops.dto.PageResult;
import ma.dental_ops.dto.PaiementDTO;
import ma.dental_ops.dto.PaiementRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.repository.api.FactureRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.implementation.CaisseServiceImpl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CaisseServiceTest extends TestCase {

    private final List<FactureDTO> factures = new ArrayList<>();
    private CaisseServiceImpl service;

    @Override
    protected void setUp() {
        service = new CaisseServiceImpl(new FakeFactureRepository(), new FakePatientRepository());
        connecter(StatutUtilisateur.SECRETAIRE);
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    private static void connecter(StatutUtilisateur role) {
        Session.getInstance().connecter(Utilisateur.builder().idUtilisateur(10L).statutUtilisateur(role).build());
    }

    // CA-31 : après un paiement de 300,00 MAD sur une facture de 850,00 MAD, le reste affiche 550,00 MAD
    public void testCA31ResteApresPaiement() {
        facture(1, "850.00", "0", "EN_ATTENTE");
        assertEquals(new BigDecimal("850.00"), service.getSituationFinanciere(1L).data().getResteAPayer());

        factures.get(0).setMontantPaye(new BigDecimal("300.00")); // paiement enregistré, puis rechargement

        SituationFinanciereDTO s = service.getSituationFinanciere(1L).data();
        assertEquals(new BigDecimal("550.00"), s.getResteAPayer());
        assertEquals("550,00 MAD", CaisseServiceImpl.formaterMAD(s.getResteAPayer()));
    }

    public void testMedecinConsulteEnLecture() {
        connecter(StatutUtilisateur.MEDECIN);
        assertTrue(service.getSituationFinanciere(1L).succes());
    }

    public void testAdministrateurRefuse() {
        connecter(StatutUtilisateur.ADMINISTRATEUR);
        ResponseDTO<SituationFinanciereDTO> reponse = service.getSituationFinanciere(1L);
        assertFalse(reponse.succes());
        assertEquals(Session.MESSAGE_DROIT_REFUSE, reponse.message());
    }

    public void testSansConnexionRefuse() {
        Session.getInstance().deconnecter();
        assertFalse(service.getSituationFinanciere(1L).succes());
    }

    public void testFormatMilliers() {
        assertEquals("1 250,50 MAD", CaisseServiceImpl.formaterMAD(new BigDecimal("1250.5")));
    }

    private void facture(long id, String total, String paye, String statut) {
        factures.add(FactureDTO.builder().id(id).dateFacture(LocalDate.of(2026, 11, 1))
                .montantTotal(new BigDecimal(total)).montantPaye(new BigDecimal(paye)).statut(statut).build());
    }

    public void testTotauxAvecFacturePayeeEtPartielle() {
        facture(1, "450.00", "450.00", "PAYEE");
        facture(2, "400.00", "200.00", "EN_ATTENTE");

        ResponseDTO<SituationFinanciereDTO> reponse = service.getSituationFinanciere(1L);

        assertTrue(reponse.succes());
        SituationFinanciereDTO s = reponse.data();
        assertEquals(new BigDecimal("850.00"), s.getTotalFacture());
        assertEquals(new BigDecimal("650.00"), s.getTotalPaye());
        assertEquals(new BigDecimal("200.00"), s.getResteAPayer());
        assertEquals(1, s.getNombreFacturesImpayees());
        assertEquals(new BigDecimal("200.00"), s.getFactures().get(1).getResteAPayer());
    }

    public void testFactureAnnuleeNeComptePas() {
        facture(1, "300.00", "0", "ANNULEE");
        facture(2, "100.00", "0", "EN_ATTENTE");

        SituationFinanciereDTO s = service.getSituationFinanciere(1L).data();

        assertEquals(new BigDecimal("100.00"), s.getTotalFacture());
        assertEquals(new BigDecimal("100.00"), s.getResteAPayer());
        assertEquals(2, s.getFactures().size());
    }

    public void testTropPayeNeDonnePasDeResteNegatif() {
        facture(1, "100.00", "120.00", "PAYEE");

        SituationFinanciereDTO s = service.getSituationFinanciere(1L).data();

        assertEquals(0, s.getResteAPayer().signum());
        assertEquals(0, s.getNombreFacturesImpayees());
    }

    public void testPatientSansFacture() {
        ResponseDTO<SituationFinanciereDTO> reponse = service.getSituationFinanciere(1L);

        assertTrue(reponse.succes());
        assertEquals(0, reponse.data().getTotalFacture().signum());
        assertEquals("Aucune facture pour ce patient.", reponse.message());
    }

    public void testPatientInconnu() {
        ResponseDTO<SituationFinanciereDTO> reponse = service.getSituationFinanciere(99L);

        assertFalse(reponse.succes());
        assertNull(reponse.data());
    }

    // ---------------------------------------------------------------
    // Création de facture, encaissement, annulation, caisse du jour
    // ---------------------------------------------------------------

    public void testCreerFactureCalculeLeTotal() {
        ResponseDTO<FactureDTO> reponse = service.creerFacture(new FactureRequestDTO(1L, List.of(
                new LigneFactureDTO("Détartrage", 1, new BigDecimal("350")),
                new LigneFactureDTO("Radio", 2, new BigDecimal("250.00")))));

        assertTrue(reponse.message(), reponse.succes());
        assertEquals(new BigDecimal("850.00"), reponse.data().getMontantTotal());
        assertEquals(new BigDecimal("850.00"), reponse.data().getResteAPayer());
        assertEquals("EN_ATTENTE", reponse.data().getStatut());
    }

    public void testCreerFactureSansLigneRefuse() {
        assertFalse(service.creerFacture(new FactureRequestDTO(1L, List.of())).succes());
        assertTrue(factures.isEmpty());
    }

    public void testCreerFacturePrixNegatifRefuse() {
        assertFalse(service.creerFacture(new FactureRequestDTO(1L, List.of(
                new LigneFactureDTO("Soin", 1, new BigDecimal("-10"))))).succes());
    }

    public void testCreerFacturePatientArchiveRefuse() {
        assertFalse(service.creerFacture(new FactureRequestDTO(2L, List.of(
                new LigneFactureDTO("Soin", 1, new BigDecimal("100"))))).succes());
    }

    public void testMedecinNePeutPasFacturer() {
        connecter(StatutUtilisateur.MEDECIN);
        ResponseDTO<FactureDTO> reponse = service.creerFacture(new FactureRequestDTO(1L, List.of(
                new LigneFactureDTO("Soin", 1, new BigDecimal("100")))));
        assertFalse(reponse.succes());
        assertEquals(Session.MESSAGE_DROIT_REFUSE, reponse.message());
    }

    // CA-31 de bout en bout : facture 850, paiement 300, reste 550
    public void testEncaisserPartielPuisSolde() {
        facture(1, "850.00", "0", "EN_ATTENTE");

        ResponseDTO<FactureDTO> r1 = service.encaisserPaiement(new PaiementRequestDTO(1L, new BigDecimal("300"), "ESPECES"));
        assertTrue(r1.message(), r1.succes());
        assertEquals(new BigDecimal("550.00"), r1.data().getResteAPayer());
        assertEquals("EN_ATTENTE", r1.data().getStatut());
        assertEquals(new BigDecimal("550.00"), service.getSituationFinanciere(1L).data().getResteAPayer());

        ResponseDTO<FactureDTO> r2 = service.encaisserPaiement(new PaiementRequestDTO(1L, new BigDecimal("550"), "CARTE"));
        assertTrue(r2.succes());
        assertEquals(0, r2.data().getResteAPayer().signum());
        assertEquals("PAYEE", r2.data().getStatut());
    }

    public void testEncaisserPlusQueLeResteRefuse() {
        facture(1, "850.00", "300.00", "EN_ATTENTE");
        ResponseDTO<FactureDTO> reponse = service.encaisserPaiement(new PaiementRequestDTO(1L, new BigDecimal("600"), "ESPECES"));
        assertFalse(reponse.succes());
        assertEquals(new BigDecimal("300.00"), factures.get(0).getMontantPaye());
    }

    public void testEncaisserMontantNulOuModeInvalideRefuse() {
        facture(1, "850.00", "0", "EN_ATTENTE");
        assertFalse(service.encaisserPaiement(new PaiementRequestDTO(1L, BigDecimal.ZERO, "ESPECES")).succes());
        assertFalse(service.encaisserPaiement(new PaiementRequestDTO(1L, BigDecimal.TEN, "CHEQUE")).succes());
        assertFalse(service.encaisserPaiement(new PaiementRequestDTO(1L, new BigDecimal("1.234"), "ESPECES")).succes());
    }

    public void testEncaisserFactureAnnuleeRefuse() {
        facture(1, "850.00", "0", "ANNULEE");
        assertFalse(service.encaisserPaiement(new PaiementRequestDTO(1L, BigDecimal.TEN, "ESPECES")).succes());
    }

    public void testAnnulerFactureSansPaiement() {
        facture(1, "850.00", "0", "EN_ATTENTE");
        ResponseDTO<FactureDTO> reponse = service.annulerFacture(1L);
        assertTrue(reponse.succes());
        assertEquals("ANNULEE", factures.get(0).getStatut());
    }

    public void testAnnulerFactureAvecPaiementRefuse() {
        facture(1, "850.00", "300.00", "EN_ATTENTE");
        assertFalse(service.annulerFacture(1L).succes());
        assertEquals("EN_ATTENTE", factures.get(0).getStatut());
    }

    public void testCaisseDuJourParMode() {
        facture(1, "850.00", "0", "EN_ATTENTE");
        service.encaisserPaiement(new PaiementRequestDTO(1L, new BigDecimal("300"), "ESPECES"));
        service.encaisserPaiement(new PaiementRequestDTO(1L, new BigDecimal("100"), "CARTE"));

        connecter(StatutUtilisateur.MEDECIN); // lecture seule autorisée
        ResponseDTO<CaisseJourDTO> reponse = service.getCaisseDuJour(LocalDate.now());

        assertTrue(reponse.succes());
        assertEquals(new BigDecimal("400.00"), reponse.data().getTotalEncaisse());
        assertEquals(2, reponse.data().getNombrePaiements());
        assertEquals(new BigDecimal("300.00"), reponse.data().getTotalParMode().get("ESPECES"));
        assertEquals(new BigDecimal("100.00"), reponse.data().getTotalParMode().get("CARTE"));
        assertEquals(0, reponse.data().getTotalParMode().get("VIREMENT").signum());
    }

    /** Faux repository en mémoire : les factures de la liste, les paiements ajoutés à montantPaye. */
    private final class FakeFactureRepository implements FactureRepository {
        private final List<PaiementDTO> paiements = new ArrayList<>();

        @Override public List<FactureDTO> findFacturesAvecPaiements(Long patientId) { return factures; }

        @Override public FactureDTO findFactureAvecPaiements(Long factureId) {
            return factures.stream().filter(f -> f.getId().equals(factureId)).findFirst()
                    .map(f -> FactureDTO.builder().id(f.getId()).patientId(1L).dateFacture(f.getDateFacture())
                            .montantTotal(f.getMontantTotal()).montantPaye(f.getMontantPaye()).statut(f.getStatut()).build())
                    .orElse(null);
        }

        @Override public Long creerFacture(Long patientId, LocalDate date, BigDecimal total, List<LigneFactureDTO> lignes) {
            long id = factures.size() + 1;
            factures.add(FactureDTO.builder().id(id).patientId(patientId).dateFacture(date)
                    .montantTotal(total).montantPaye(BigDecimal.ZERO).statut("EN_ATTENTE").build());
            return id;
        }

        @Override public void enregistrerPaiement(Long factureId, BigDecimal montant, LocalDate date, String mode) {
            FactureDTO f = factures.stream().filter(x -> x.getId().equals(factureId)).findFirst().orElseThrow();
            f.setMontantPaye(f.getMontantPaye().add(montant));
            if (f.getMontantPaye().compareTo(f.getMontantTotal()) >= 0) f.setStatut("PAYEE");
            paiements.add(PaiementDTO.builder().id((long) paiements.size() + 1).factureId(factureId)
                    .patient("Youssef Alami").datePaiement(date).montant(montant).modePaiement(mode).build());
        }

        @Override public void updateStatut(Long factureId, String statut) {
            factures.stream().filter(x -> x.getId().equals(factureId)).findFirst().orElseThrow().setStatut(statut);
        }

        @Override public List<PaiementDTO> findPaiementsDuJour(LocalDate date) {
            return paiements.stream().filter(p -> p.getDatePaiement().equals(date)).toList();
        }
    }

    private static final class FakePatientRepository implements PatientRepository {
        @Override public Patient findById(Long id) {
            if (id == 2L) return Patient.builder().id(2L).nom("Archive").prenom("Patient").archive(true).build();
            return id == 1L ? Patient.builder().id(1L).nom("Alami").prenom("Youssef").build() : null;
        }
        @Override public Patient save(Patient patient) { throw new UnsupportedOperationException(); }
        @Override public Patient save(Patient patient, Connection connection) { throw new UnsupportedOperationException(); }
        @Override public List<Patient> findAll() { return List.of(); }
        @Override public void update(Patient patient) { throw new UnsupportedOperationException(); }
        @Override public void updateArchiveStatus(Long id, boolean archive) { throw new UnsupportedOperationException(); }
        @Override public List<Patient> searchByNomOrTelephone(String searchTerm) { return List.of(); }
        @Override public PageResult<Patient> searchPage(String searchTerm, int page, int pageSize) {
            return new PageResult<>(List.of(), page, pageSize, 0);
        }
    }
}
