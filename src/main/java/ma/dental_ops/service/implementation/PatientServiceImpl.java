
package ma.dental_ops.service.implementation;

import ma.dental_ops.config.DataSource;
import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.dto.DossierMedecinDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.api.PatientService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final DossierMedicalRepository dossierRepository;

    public PatientServiceImpl(
            PatientRepository patientRepository,
            DossierMedicalRepository dossierRepository) {

        this.patientRepository = patientRepository;
        this.dossierRepository = dossierRepository;
    }

    @Override
    public Patient creerPatientAvecDossier(Patient patient, Long medecinId) {

        try (Connection connection =
                     DataSource.getInstance().getConnection()) {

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

                // Validation de la transaction
                connection.commit();

                return patientSauve;

            } catch (Exception e) {

                // Annulation si une opération échoue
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
                    "Erreur de connexion à la base de données",
                    e
            );
        }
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
            throw new RuntimeException(
                    "Patient introuvable pour l'archivage"
            );
        }

        patientRepository.updateArchiveStatus(patientId, archive);
    }

    @Override
    public List<PatientSecretariatDTO> rechercherPatients(String terme) {

        List<Patient> patients =
                patientRepository.searchByNomOrTelephone(terme);

        return patients.stream()
                .map(p -> PatientSecretariatDTO.builder()
                        .id(p.getId())
                        .nom(p.getNom())
                        .prenom(p.getPrenom())
                        .dateNaissance(p.getDateNaissance())
                        .telephone(p.getTelephone())
                        .email(p.getEmail())
                        .archive(p.isArchive())
                        .build())
                .toList();
    }
}
