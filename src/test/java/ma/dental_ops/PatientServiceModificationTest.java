package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.dto.PageResult;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.implementation.PatientServiceImpl;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PatientServiceModificationTest extends TestCase {

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    private FakePatientRepository patients;
    private PatientServiceImpl service;

    @Override
    protected void setUp() {
        // BNF-01 : les services exigent une session ; le médecin a les droits utiles ici
        Session.getInstance().connecter(Utilisateur.builder().idUtilisateur(1L)
                .statutUtilisateur(StatutUtilisateur.MEDECIN).actif(true).build());
        patients = new FakePatientRepository();
        patients.stock.put(1L, Patient.builder().id(1L).nom("Alami").prenom("Youssef").build());
        patients.stock.put(2L, Patient.builder().id(2L).nom("Bennani").prenom("Sara").archive(true).build());
        service = new PatientServiceImpl(patients, new FakeDossierRepository(), JdbcConnectionFactory.getInstance());
    }

    public void testModificationNettoieEtEnregistre() {
        PatientRequestDTO modifie = PatientRequestDTO.builder().id(1L).nom("  Alami ").prenom("Youssef")
                .telephone(" 0611223344 ").email(" ").build();
        ResponseDTO<PatientSecretariatDTO> reponse = service.modifierPatient(modifie);

        assertTrue(reponse.message(), reponse.succes());
        assertEquals("Alami", reponse.data().getNom());
        Patient enBase = patients.stock.get(1L);
        assertEquals("Alami", enBase.getNom());
        assertEquals("0611223344", enBase.getTelephone());
        assertNull(enBase.getEmail());
    }

    public void testNomObligatoire() {
        ResponseDTO<PatientSecretariatDTO> reponse = service.modifierPatient(
                PatientRequestDTO.builder().id(1L).nom(" ").prenom("Youssef").build());

        assertFalse("Le nom est obligatoire", reponse.succes());
        assertNull(reponse.data());
        assertEquals(0, patients.updates);
    }

    public void testEmailInvalideRefuse() {
        ResponseDTO<PatientSecretariatDTO> reponse = service.modifierPatient(
                PatientRequestDTO.builder().id(1L).nom("Alami").prenom("Youssef").email("pas-un-email").build());

        assertFalse("E-mail invalide", reponse.succes());
        assertEquals("Adresse e-mail invalide.", reponse.message());
        assertEquals(0, patients.updates);
    }

    public void testPatientArchiveNonModifiable() {
        ResponseDTO<PatientSecretariatDTO> reponse = service.modifierPatient(
                PatientRequestDTO.builder().id(2L).nom("Bennani").prenom("Sara").build());

        assertFalse("Un patient archivé ne se modifie pas", reponse.succes());
        assertEquals(0, patients.updates);
    }

    public void testCreationSansMedecinRefusee() {
        ResponseDTO<PatientSecretariatDTO> reponse = service.creerPatientAvecDossier(
                PatientRequestDTO.builder().nom("Nouveau").prenom("Patient").build());

        assertFalse("Le médecin référent est obligatoire", reponse.succes());
        assertEquals(2, patients.stock.size());
    }

    public void testArchivageRenvoieLeNouvelEtat() {
        ResponseDTO<PatientSecretariatDTO> reponse = service.archiverPatient(1L, true);

        assertTrue(reponse.succes());
        assertTrue(reponse.data().isArchive());
        assertTrue(patients.stock.get(1L).isArchive());
    }

    public void testArchivagePatientInconnu() {
        ResponseDTO<PatientSecretariatDTO> reponse = service.archiverPatient(99L, true);

        assertFalse(reponse.succes());
        assertNull(reponse.data());
    }

    private static final class FakePatientRepository implements PatientRepository {
        final Map<Long, Patient> stock = new HashMap<>();
        int updates;

        @Override public Patient findById(Long id) {
            Patient p = stock.get(id);
            return p == null ? null : Patient.builder().id(p.getId()).nom(p.getNom()).prenom(p.getPrenom())
                    .telephone(p.getTelephone()).email(p.getEmail()).archive(p.isArchive()).build();
        }
        @Override public void update(Patient patient) { updates++; stock.put(patient.getId(), patient); }
        @Override public Patient save(Patient patient) { throw new UnsupportedOperationException(); }
        @Override public Patient save(Patient patient, Connection connection) { throw new UnsupportedOperationException(); }
        @Override public List<Patient> findAll() { return new ArrayList<>(stock.values()); }
        @Override public void updateArchiveStatus(Long id, boolean archive) { stock.get(id).setArchive(archive); }
        @Override public List<Patient> searchByNomOrTelephone(String searchTerm) { return List.of(); }
        @Override public PageResult<Patient> searchPage(String searchTerm, int page, int pageSize) {
            return new PageResult<>(List.of(), page, pageSize, 0);
        }
    }

    private static final class FakeDossierRepository implements DossierMedicalRepository {
        @Override public DossierMedical save(DossierMedical dossier) { throw new UnsupportedOperationException(); }
        @Override public DossierMedical findByPatientId(Long patientId) { return null; }
        @Override public DossierMedical save(DossierMedical dossier, Connection connection) { throw new UnsupportedOperationException(); }
    }
}
