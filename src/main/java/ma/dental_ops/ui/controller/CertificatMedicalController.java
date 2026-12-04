
package ma.dental_ops.ui.controller;

import ma.dental_ops.domain.CertificatMedical;
import ma.dental_ops.service.api.CertificatMedicalService;

import java.util.List;

public class CertificatMedicalController {

    private final CertificatMedicalService service;

    public CertificatMedicalController(CertificatMedicalService service) {
        this.service = service;
    }

    public CertificatMedical creerCertificat(CertificatMedical certificat) {
        return service.creerCertificat(certificat);
    }

    public CertificatMedical rechercherCertificat(Long id) {
        return service.rechercherCertificat(id);
    }

    public List<CertificatMedical> afficherCertificats() {
        return service.afficherTousLesCertificats();
    }

    public void supprimerCertificat(Long id) {
        service.supprimerCertificat(id);
    }
}
