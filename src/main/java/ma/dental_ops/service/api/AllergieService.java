
package ma.dental_ops.service.api;

import ma.dental_ops.domain.Allergie;

import java.util.List;

public interface AllergieService {

    // Consulter les allergies d'un patient
    List<Allergie> getAllergiesByPatientId(Long patientId);

    // Ajouter une allergie à un patient
    void ajouterAllergie(
            Long patientId,
            Long allergieId,
            String severite,
            String observations
    );

    // Supprimer une allergie d'un patient
    void supprimerAllergie(Long patientId, Long allergieId);
}
