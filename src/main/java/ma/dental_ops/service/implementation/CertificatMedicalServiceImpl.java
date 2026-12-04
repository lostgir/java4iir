
package ma.dental_ops.service.implementation;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.enums.Droit;

import ma.dental_ops.domain.CertificatMedical;
import ma.dental_ops.repository.api.CertificatMedicalRepository;
import ma.dental_ops.service.api.CertificatMedicalService;

import java.util.List;

public class CertificatMedicalServiceImpl implements CertificatMedicalService {

    private final CertificatMedicalRepository repository;

    public CertificatMedicalServiceImpl(CertificatMedicalRepository repository) {
        this.repository = repository;
    }

    @Override
    public CertificatMedical creerCertificat(CertificatMedical certificat) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);

        if (certificat == null) {
            throw new IllegalArgumentException("Certificat obligatoire");
        }

        if (certificat.getConsultationId() == null) {
            throw new IllegalArgumentException("ID consultation obligatoire");
        }

        if (certificat.getDateCertificat() == null) {
            throw new IllegalArgumentException("Date obligatoire");
        }

        if (certificat.getMotif() == null || certificat.getMotif().isBlank()) {
            throw new IllegalArgumentException("Motif obligatoire");
        }

        if (certificat.getDureeRepos() != null && certificat.getDureeRepos() < 0) {
            throw new IllegalArgumentException("Durée de repos invalide");
        }

        return repository.save(certificat);
    }

    @Override
    public CertificatMedical rechercherCertificat(Long id) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }
        return repository.findById(id);
    }

    @Override
    public List<CertificatMedical> afficherTousLesCertificats() {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);
        return repository.findAll();
    }

    @Override
    public void supprimerCertificat(Long id) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }
        repository.deleteById(id);
    }
}
