package ma.dental_ops.ui.controller;

import ma.dental_ops.domain.AntecedentMedical;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.service.api.AntecedentMedicalService;
import ma.dental_ops.service.api.PatientService;

import java.util.List;
import java.util.Objects;

/** US-07 : écran des antécédents médicaux (passe uniquement par les services). */
public class AntecedentController {

    private final AntecedentMedicalService antecedentService;
    private final PatientService patientService;

    public AntecedentController(AntecedentMedicalService antecedentService, PatientService patientService) {
        this.antecedentService = Objects.requireNonNull(antecedentService);
        this.patientService = Objects.requireNonNull(patientService);
    }

    /** Patients non archivés, pour la liste déroulante. */
    public List<PatientSecretariatDTO> getPatients() {
        return patientService.rechercherPatients("").stream()
                .filter(p -> !p.isArchive())
                .toList();
    }

    public List<AntecedentMedical> getAntecedents(Long patientId) {
        return antecedentService.consulterParPatient(patientId);
    }

    public AntecedentMedical ajouter(Long patientId, AntecedentMedical antecedent) {
        return antecedentService.ajouter(patientId, antecedent);
    }

    public AntecedentMedical modifier(AntecedentMedical antecedent) {
        return antecedentService.modifier(antecedent);
    }

    public void supprimer(Long antecedentId) {
        antecedentService.supprimer(antecedentId);
    }
}
