
package ma.dental_ops;

import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.config.ApplicationContext;
import ma.dental_ops.service.api.PatientService;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.ResponseDTO;

public class TestPatientService {

    public static void main(String[] args) {

        System.out.println("--- Début des tests ---");

        ApplicationContext context = ApplicationContext.getInstance();
        PatientRepository patientRepo = context.getBean(PatientRepository.class);
        DossierMedicalRepository dossierRepo = context.getBean(DossierMedicalRepository.class);
        PatientService service = context.getBean(PatientService.class);

        // TEST 1 : US-02 - Création du patient

        PatientRequestDTO patient = PatientRequestDTO.builder()
                .nom("TestTransaction")
                .prenom("Jean")
                .telephone("0612345678")
                .email("test.transaction@gmail.com")
                .medecinId(1L)
                .build();

        ResponseDTO<PatientSecretariatDTO> reponse = service.creerPatientAvecDossier(patient);
        PatientSecretariatDTO resultat = reponse.data();

        if (reponse.succes() && resultat.getId() != null) {
            System.out.println("Test US-02 (Création) : RÉUSSI");
            System.out.println("ID Patient : " + resultat.getId());
        } else {
            System.out.println("Test US-02 (Création) : ÉCHEC - " + reponse.message());
            return;
        }

        // TEST 2 : BNF-03 - Vérification du dossier

        DossierMedical dossier =
                dossierRepo.findByPatientId(resultat.getId());

        if (dossier != null) {
            System.out.println("Test BNF-03 (Création du dossier médical) : RÉUSSI");
            System.out.println("ID Dossier : " + dossier.getId());
        } else {
            System.out.println("Test BNF-03 : ÉCHEC");
        }

        // TEST 3 : US-03 - Archivage du patient

        service.archiverPatient(resultat.getId(), true);

        PatientSecretariatDTO patientArchive =
                service.getPatientPourSecretariat(resultat.getId());

        if (patientArchive != null && patientArchive.isArchive()) {
            System.out.println("Test US-03 (Archivage) : RÉUSSI");
        } else {
            System.out.println("Test US-03 (Archivage) : ÉCHEC");
        }

        // TEST 4 : BNF-03 - Vérification du ROLLBACK

        System.out.println("\n--- TEST ROLLBACK ---");

        PatientRequestDTO patientTest = PatientRequestDTO.builder()
                .nom("PatientRollback")
                .prenom("Test")
                .telephone("0600000000")
                .email("rollback@gmail.com")
                .medecinId(-999L) // médecin inexistant : la création du dossier échoue
                .build();

        ResponseDTO<PatientSecretariatDTO> reponseRollback = service.creerPatientAvecDossier(patientTest);

        if (reponseRollback.succes()) {
            System.out.println("Test ROLLBACK : ÉCHEC (aucune erreur provoquée)");
        } else {
            System.out.println("Erreur provoquée lors de la création du dossier : " + reponseRollback.message());

            boolean patientEnBase = !patientRepo.searchByNomOrTelephone("PatientRollback").isEmpty();

            if (!patientEnBase) {
                System.out.println("Test ROLLBACK : RÉUSSI");
                System.out.println("Le patient n'a pas été conservé dans la base.");
            } else {
                System.out.println("Test ROLLBACK : ÉCHEC");
                System.out.println("Le patient existe encore dans la base !");
            }
        }

        System.out.println("\n--- Fin des tests ---");
    }
}
