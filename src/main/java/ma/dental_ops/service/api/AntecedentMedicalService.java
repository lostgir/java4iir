package ma.dental_ops.service.api;

import ma.dental_ops.domain.AntecedentMedical;

import java.util.List;

/**
 * US-07 : antécédents médicaux d'un patient, rattachés à son dossier médical.
 * Réservé au médecin (droit GERER_DOSSIER_MEDICAL).
 */
public interface AntecedentMedicalService {

    /** Ajoute un antécédent au dossier médical du patient. */
    AntecedentMedical ajouter(Long patientId, AntecedentMedical antecedent);

    /** Antécédents du dossier médical du patient (liste vide s'il n'a pas de dossier). */
    List<AntecedentMedical> consulterParPatient(Long patientId);

    List<AntecedentMedical> consulterParDossier(Long dossierId);

    AntecedentMedical consulterParId(Long id);

    AntecedentMedical modifier(AntecedentMedical antecedent);

    void supprimer(Long id);
}
