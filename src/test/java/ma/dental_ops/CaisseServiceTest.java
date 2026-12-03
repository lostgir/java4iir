package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.PageResult;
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
        FactureRepository factureRepository = patientId -> factures;
        service = new CaisseServiceImpl(factureRepository, new FakePatientRepository());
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

    private static final class FakePatientRepository implements PatientRepository {
        @Override public Patient findById(Long id) {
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
