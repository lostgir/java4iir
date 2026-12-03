
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Medicament;
import java.util.List;

public interface MedicamentRepository {

    Medicament save(Medicament medicament);

    Medicament findById(Long id);

    List<Medicament> findAll();

    void updateStock(Long id, Integer stock);
}
