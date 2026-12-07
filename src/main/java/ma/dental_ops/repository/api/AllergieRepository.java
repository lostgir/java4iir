
package ma.dental_ops.repository.api;

import java.util.List;
import ma.dental_ops.domain.Allergie;

public interface AllergieRepository {

    List<Allergie> findByPatientId(Long patientId);

    void addAllergieToPatient(
            Long patientId,
            Long allergieId,
            String severite,
            String observations
    );

    void removeAllergieFromPatient(Long patientId, Long allergieId);
}
