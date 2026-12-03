package ma.dental_ops.service.api;

import ma.dental_ops.domain.Consultation;
import java.util.List;

public interface ConsultationService {
    Consultation creer(Long dossierId, Long rendezVousId);
    Consultation consulter(Long dossierId, Long consultationId);
    List<Consultation> lister(Long dossierId);
    void enregistrerObservation(Long dossierId, Long consultationId, String observation);
    void cloturer(Long dossierId, Long consultationId);
}
