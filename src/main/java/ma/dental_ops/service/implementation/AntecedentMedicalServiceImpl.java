package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.AntecedentMedical;
import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.repository.api.AntecedentMedicalRepository;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.service.api.AntecedentMedicalService;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class AntecedentMedicalServiceImpl implements AntecedentMedicalService {

    private final AntecedentMedicalRepository antecedentRepository;
    private final DossierMedicalRepository dossierRepository;

    public AntecedentMedicalServiceImpl(AntecedentMedicalRepository antecedentRepository,
                                        DossierMedicalRepository dossierRepository) {
        this.antecedentRepository = Objects.requireNonNull(antecedentRepository);
        this.dossierRepository = Objects.requireNonNull(dossierRepository);
    }

    @Override
    public AntecedentMedical ajouter(Long patientId, AntecedentMedical antecedent) {
        Session.getInstance().exiger(Droit.GERER_DOSSIER_MEDICAL);
        if (patientId == null) {
            throw new IllegalArgumentException("Patient obligatoire");
        }
        DossierMedical dossier = dossierRepository.findByPatientId(patientId);
        if (dossier == null) {
            throw new IllegalArgumentException("Aucun dossier médical pour ce patient");
        }
        valider(antecedent);
        antecedent.setId(null);
        antecedent.setDossierId(dossier.getId());
        return antecedentRepository.save(antecedent);
    }

    @Override
    public List<AntecedentMedical> consulterParPatient(Long patientId) {
        Session.getInstance().exiger(Droit.GERER_DOSSIER_MEDICAL);
        if (patientId == null) {
            throw new IllegalArgumentException("Patient obligatoire");
        }
        DossierMedical dossier = dossierRepository.findByPatientId(patientId);
        return dossier == null ? List.of() : antecedentRepository.findByDossierId(dossier.getId());
    }

    @Override
    public List<AntecedentMedical> consulterParDossier(Long dossierId) {
        Session.getInstance().exiger(Droit.GERER_DOSSIER_MEDICAL);
        if (dossierId == null) {
            throw new IllegalArgumentException("Dossier obligatoire");
        }
        return antecedentRepository.findByDossierId(dossierId);
    }

    @Override
    public AntecedentMedical consulterParId(Long id) {
        Session.getInstance().exiger(Droit.GERER_DOSSIER_MEDICAL);
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }
        return antecedentRepository.findById(id);
    }

    @Override
    public AntecedentMedical modifier(AntecedentMedical antecedent) {
        Session.getInstance().exiger(Droit.GERER_DOSSIER_MEDICAL);
        valider(antecedent);
        if (antecedent.getId() == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }
        AntecedentMedical existant = antecedentRepository.findById(antecedent.getId());
        if (existant == null) {
            throw new IllegalArgumentException("Antécédent introuvable");
        }
        // Le dossier d'un antécédent ne change pas.
        antecedent.setDossierId(existant.getDossierId());
        return antecedentRepository.update(antecedent);
    }

    @Override
    public void supprimer(Long id) {
        Session.getInstance().exiger(Droit.GERER_DOSSIER_MEDICAL);
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }
        antecedentRepository.deleteById(id);
    }

    private static void valider(AntecedentMedical antecedent) {
        if (antecedent == null) {
            throw new IllegalArgumentException("Antécédent obligatoire");
        }
        if (antecedent.getTypeAntecedent() == null || antecedent.getTypeAntecedent().isBlank()) {
            throw new IllegalArgumentException("Type d'antécédent obligatoire");
        }
        if (antecedent.getDescription() == null || antecedent.getDescription().isBlank()) {
            throw new IllegalArgumentException("Description obligatoire");
        }
        if (antecedent.getDateDebut() != null && antecedent.getDateDebut().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La date de début ne peut pas être dans le futur");
        }
        antecedent.setTypeAntecedent(antecedent.getTypeAntecedent().trim());
        antecedent.setDescription(antecedent.getDescription().trim());
    }
}
