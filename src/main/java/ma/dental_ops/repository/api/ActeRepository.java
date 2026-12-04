
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Acte;
import java.util.List;

public interface ActeRepository {

    Acte save(Acte acte);

    Acte findById(Long id);

    List<Acte> findAll();

    Acte update(Acte acte);

    void deleteById(Long id);
}
