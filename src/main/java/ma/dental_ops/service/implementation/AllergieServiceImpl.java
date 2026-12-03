
package ma.dental_ops.service.implementation;

import ma.dental_ops.domain.Allergie;
import ma.dental_ops.repository.api.AllergieRepository;
import ma.dental_ops.service.api.AllergieService;

import java.util.List;

public class AllergieServiceImpl implements AllergieService {

    private final AllergieRepository allergieRepository;

    public AllergieServiceImpl(AllergieRepository allergieRepository) {
        this.allergieRepository = allergieRepository;
    }

    @Override
    public List<Allergie> getAllergiesByPatientId(Long patientId) {

        if (patientId == null || patientId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du patient invalide"
            );
        }

        return allergieRepository.findByPatientId(patientId);
    }

    @Override
    public void ajouterAllergie(
            Long patientId,
            Long allergieId,
            String severite,
            String observations) {

        if (patientId == null || patientId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du patient invalide"
            );
        }

        if (allergieId == null || allergieId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant de l'allergie invalide"
            );
        }

        if (severite == null ||
                !(severite.equals("FAIBLE")
                        || severite.equals("MODEREE")
                        || severite.equals("ELEVEE"))) {

            throw new IllegalArgumentException(
                    "Sévérité invalide : FAIBLE, MODEREE ou ELEVEE"
            );
        }

        allergieRepository.addAllergieToPatient(
                patientId,
                allergieId,
                severite,
                observations
        );
    }

    @Override
    public void supprimerAllergie(Long patientId, Long allergieId) {

        if (patientId == null || patientId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du patient invalide"
            );
        }

        if (allergieId == null || allergieId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant de l'allergie invalide"
            );
        }

        allergieRepository.removeAllergieFromPatient(
                patientId,
                allergieId
        );
    }
}
