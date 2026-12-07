
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.CertificatMedical;
import java.util.List;

public interface CertificatMedicalRepository {

    CertificatMedical save(CertificatMedical certificat);

    CertificatMedical findById(Long id);

    List<CertificatMedical> findAll();

    void deleteById(Long id);
}
