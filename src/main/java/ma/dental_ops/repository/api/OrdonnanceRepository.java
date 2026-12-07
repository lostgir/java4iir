
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Ordonnance;
import java.util.List;

public interface OrdonnanceRepository {

    Ordonnance save(Ordonnance ordonnance);

    Ordonnance findById(Long id);

    List<Ordonnance> findAll();

    Ordonnance update(Ordonnance ordonnance);

    void deleteById(Long id);
}
