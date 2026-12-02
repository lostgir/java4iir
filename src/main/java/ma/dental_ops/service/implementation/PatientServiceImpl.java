package ma.dental_ops.service.implementation;

import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.dto.DossierMedecinDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.PageResult;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.api.PatientService;
import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.service.shared.transaction.JdbcTransactionManager;
import ma.dental_ops.service.shared.transaction.TransactionManager;

import java.util.List;

public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final DossierMedicalRepository dossierRepository;
    private final TransactionManager transactionManager;

    /** Constructeur utilisé par l'ApplicationContext. */
    public PatientServiceImpl(
            PatientRepository patientRepository,
            DossierMedicalRepository dossierRepository,
            TransactionManager transactionManager) {
        this.patientRepository = java.util.Objects.requireNonNull(patientRepository);
        this.dossierRepository = java.util.Objects.requireNonNull(dossierRepository);
        this.transactionManager = java.util.Objects.requireNonNull(transactionManager);
    }

    /** Conservé pour compatibilité : crée un JdbcTransactionManager sur la fabrique. */
    public PatientServiceImpl(
            PatientRepository patientRepository,
            DossierMedicalRepository dossierRepository,
            JdbcConnectionFactory connectionFactory) {
        this(patientRepository, dossierRepository, new JdbcTransactionManager(connectionFactory));
    }

    /**
     * US-02 / RG-01 : le patient et son dossier médical sont créés dans la
     * même transaction. Si l'un échoue, aucun des deux n'est enregistré.
     */
    @Override
    public Patient creerPatientAvecDossier(Patient patient, Long medecinId) {
        return transactionManager.executeInTransaction(connection -> {
            // 1. Création du patient
            Patient patientSauve = patientRepository.save(patient, connection);

            // 2. Création du dossier médical, avec la même connexion
            DossierMedical dossier = DossierMedical.builder()
                    .patientId(patientSauve.getId())
                    .medecinId(medecinId)
                    .build();
            dossierRepository.save(dossier, connection);

            return patientSauve;
        });
    }

    @Override
    public PatientSecretariatDTO getPatientPourSecretariat(Long patientId) {
        Patient p = patientRepository.findById(patientId);
        if (p == null) {
            throw new RuntimeException("Patient introuvable");
        }

        return PatientSecretariatDTO.builder()
                .id(p.getId())
                .nom(p.getNom())
                .prenom(p.getPrenom())
                .dateNaissance(p.getDateNaissance())
                .telephone(p.getTelephone())
                .email(p.getEmail())
                .archive(p.isArchive())
                .build();
    }

    @Override
    public DossierMedecinDTO getDossierPourMedecin(Long patientId) {
        Patient p = patientRepository.findById(patientId);
        if (p == null) {
            throw new RuntimeException("Patient introuvable");
        }

        DossierMedical d = dossierRepository.findByPatientId(patientId);
        if (d == null) {
            throw new RuntimeException("Dossier introuvable");
        }

        return DossierMedecinDTO.builder()
                .patientId(p.getId())
                .nom(p.getNom())
                .prenom(p.getPrenom())
                .dateNaissance(p.getDateNaissance())
                .dossierId(d.getId())
                .dateCreationDossier(d.getDateCreation())
                .medecinReferentId(d.getMedecinId())
                .build();
    }

    @Override
    public void archiverPatient(Long patientId, boolean archive) {
        Patient p = patientRepository.findById(patientId);
        if (p == null) {
            throw new RuntimeException("Patient introuvable pour l'archivage");
        }
        patientRepository.updateArchiveStatus(patientId, archive);
    }

    @Override
    public List<PatientSecretariatDTO> rechercherPatients(String terme) {
        List<Patient> patients = patientRepository.searchByNomOrTelephone(terme);
        // On transforme la liste en DTO
        return patients.stream().map(p -> PatientSecretariatDTO.builder()
                .id(p.getId())
                .nom(p.getNom())
                .prenom(p.getPrenom())
                .dateNaissance(p.getDateNaissance())
                .telephone(p.getTelephone())
                .email(p.getEmail())
                .archive(p.isArchive())
                .build()).toList();
    }

    @Override
    public PageResult<PatientSecretariatDTO> rechercherPatients(String terme, int page, int pageSize) {
        if (page < 0 || pageSize < 1 || pageSize > 500) {
            throw new IllegalArgumentException("Page must be >= 0 and page size between 1 and 500");
        }
        PageResult<Patient> result = patientRepository.searchPage(terme, page, pageSize);
        List<PatientSecretariatDTO> items = result.items().stream().map(p -> PatientSecretariatDTO.builder()
                .id(p.getId()).nom(p.getNom()).prenom(p.getPrenom())
                .dateNaissance(p.getDateNaissance()).telephone(p.getTelephone())
                .email(p.getEmail()).archive(p.isArchive()).build()).toList();
        return new PageResult<>(items, result.page(), result.pageSize(), result.totalItems());
    }
}
