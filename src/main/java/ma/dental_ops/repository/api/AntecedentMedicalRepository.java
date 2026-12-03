
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.AntecedentMedical;

import java.sql.Connection;
import java.util.List;

public interface AntecedentMedicalRepository {

    AntecedentMedical save(AntecedentMedical antecedent);

    AntecedentMedical save(AntecedentMedical antecedent, Connection connection);

    List<AntecedentMedical> findByDossierId(Long dossierId);

    AntecedentMedical findById(Long id);

    AntecedentMedical update(AntecedentMedical antecedent);

    void deleteById(Long id);
}
