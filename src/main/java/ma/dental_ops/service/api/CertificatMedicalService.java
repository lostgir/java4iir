
package ma.dental_ops.service.api;

import ma.dental_ops.domain.CertificatMedical;
import java.util.List;

public interface CertificatMedicalService {

    CertificatMedical creerCertificat(CertificatMedical certificat);

    CertificatMedical rechercherCertificat(Long id);

    List<CertificatMedical> afficherTousLesCertificats();

    void supprimerCertificat(Long id);
}
