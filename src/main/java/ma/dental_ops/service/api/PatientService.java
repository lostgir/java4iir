package ma.dental_ops.service.api;

import ma.dental_ops.dto.DossierMedecinDTO;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.PageResult;
import ma.dental_ops.dto.ResponseDTO;
import java.util.List;

public interface PatientService {
    // T05 : Création atomique du patient et de son dossier médical
    ResponseDTO<PatientSecretariatDTO> creerPatientAvecDossier(PatientRequestDTO demande);

    // T07 : Récupération selon le rôle
    PatientSecretariatDTO getPatientPourSecretariat(Long patientId);
    DossierMedecinDTO getDossierPourMedecin(Long patientId);

    // T13 : Modifier un patient
    ResponseDTO<PatientSecretariatDTO> modifierPatient(PatientRequestDTO demande);

    // US-03 : Archiver / désarchiver un patient
    ResponseDTO<PatientSecretariatDTO> archiverPatient(Long patientId, boolean archive);

    // US-03 : Rechercher un patient
    List<PatientSecretariatDTO> rechercherPatients(String terme);

    PageResult<PatientSecretariatDTO> rechercherPatients(String terme, int page, int pageSize);
}
