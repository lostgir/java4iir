
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.OrdonnanceMedicament;
import java.util.List;

public interface OrdonnanceMedicamentRepository {

    OrdonnanceMedicament save(OrdonnanceMedicament ligne);

    List<OrdonnanceMedicament> findByOrdonnanceId(Long ordonnanceId);

    void deleteByOrdonnanceId(Long ordonnanceId);
}
