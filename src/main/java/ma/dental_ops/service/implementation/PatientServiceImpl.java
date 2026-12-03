package ma.dental_ops.service.implementation;

import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.dto.DossierMedecinDTO;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.PageResult;
import ma.dental_ops.dto.ResponseDTO;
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
    public ResponseDTO<PatientSecretariatDTO> creerPatientAvecDossier(PatientRequestDTO demande) {
        try {
            Patient patient = versPatient(demande);
            if (demande.getMedecinId() == null) {
                return ResponseDTO.echec("Le médecin référent est obligatoire pour créer le dossier médical.");
            }
            patient.setId(null);
            patient.setArchive(false);

            Patient patientSauve = enregistrerAvecDossier(patient, demande.getMedecinId());
            return ResponseDTO.succes(versDTO(patientSauve),
                    "Patient n° " + patientSauve.getId() + " créé avec son dossier médical.");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    // Création du patient et du dossier dans une seule transaction : tout ou rien (BNF-03)
    private Patient enregistrerAvecDossier(Patient patient, Long medecinId) {

        try (Connection connection =
                     connectionFactory.createConnection()) {

            // Début de la transaction
            connection.setAutoCommit(false);

            try {
                // 1. Création du patient
                Patient patientSauve =
                        patientRepository.save(patient, connection);

                // 2. Création du dossier médical
                DossierMedical dossier = DossierMedical.builder()
                        .patientId(patientSauve.getId())
                        .medecinId(medecinId)
                        .build();

                dossierRepository.save(dossier, connection);

                // Les deux opérations ont réussi
                connection.commit();

                return patientSauve;

            } catch (Exception e) {

                // Annulation des deux opérations
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw new RuntimeException(
                        "Échec de la création du patient et de son dossier médical",
                        e
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur de connexion à la base de données", e
            );
        }
    }

    @Override
    public PatientSecretariatDTO getPatientPourSecretariat(Long patientId) {
        Patient p = patientRepository.findById(patientId);
        if (p == null) {
            throw new RuntimeException("Patient introuvable");
        }

        return versDTO(p);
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
    public ResponseDTO<PatientSecretariatDTO> modifierPatient(PatientRequestDTO demande) {
        try {
            if (demande == null || demande.getId() == null) {
                return ResponseDTO.echec("Impossible de modifier un patient sans identifiant.");
            }
            Patient patient = versPatient(demande);

            Patient existant = patientRepository.findById(patient.getId());
            if (existant == null) {
                return ResponseDTO.echec("Patient introuvable pour la modification.");
            }
            if (existant.isArchive()) {
                return ResponseDTO.echec("Un patient archivé ne peut pas être modifié. Désarchivez-le d'abord.");
            }

            patientRepository.update(patient);
            patient.setArchive(false);
            return ResponseDTO.succes(versDTO(patient), "Patient modifié.");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    @Override
    public ResponseDTO<PatientSecretariatDTO> archiverPatient(Long patientId, boolean archive) {
        try {
            if (patientId == null) {
                return ResponseDTO.echec("Identifiant du patient manquant.");
            }
            Patient p = patientRepository.findById(patientId);
            if (p == null) {
                return ResponseDTO.echec("Patient introuvable pour l'archivage.");
            }
            patientRepository.updateArchiveStatus(patientId, archive);
            p.setArchive(archive);
            return ResponseDTO.succes(versDTO(p), archive ? "Patient archivé." : "Patient désarchivé.");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    // Vérifie et nettoie les champs saisis, puis construit l'entité (nom et prénom obligatoires).
    private Patient versPatient(PatientRequestDTO demande) {
        if (demande == null) {
            throw new IllegalArgumentException("Le patient est obligatoire.");
        }
        if (demande.getNom() == null || demande.getNom().isBlank()
                || demande.getPrenom() == null || demande.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        }
        String telephone = videVersNull(demande.getTelephone());
        String email = videVersNull(demande.getEmail());

        if (telephone != null && !telephone.matches("\\+?[0-9][0-9 ()-]{6,19}")) {
            throw new IllegalArgumentException("Numéro de téléphone invalide.");
        }
        if (email != null && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Adresse e-mail invalide.");
        }

        return Patient.builder()
                .id(demande.getId())
                .nom(demande.getNom().trim())
                .prenom(demande.getPrenom().trim())
                .telephone(telephone)
                .email(email)
                .build();
    }

    private static PatientSecretariatDTO versDTO(Patient p) {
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

    private static String videVersNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }

    @Override
    public List<PatientSecretariatDTO> rechercherPatients(String terme) {
        List<Patient> patients = patientRepository.searchByNomOrTelephone(terme);
        // On transforme la liste en DTO
        return patients.stream().map(PatientServiceImpl::versDTO).toList();
    }

    @Override
    public PageResult<PatientSecretariatDTO> rechercherPatients(String terme, int page, int pageSize) {
        if (page < 0 || pageSize < 1 || pageSize > 500) {
            throw new IllegalArgumentException("Page must be >= 0 and page size between 1 and 500");
        }
        PageResult<Patient> result = patientRepository.searchPage(terme, page, pageSize);
        List<PatientSecretariatDTO> items = result.items().stream().map(PatientServiceImpl::versDTO).toList();
        return new PageResult<>(items, result.page(), result.pageSize(), result.totalItems());
    }
}
