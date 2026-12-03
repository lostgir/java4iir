package ma.dental_ops.repository.api;

import java.time.LocalDate;
import java.util.List;
import ma.dental_ops.domain.Consultation;

public interface ConsultationRepository {

    long compterConsultations(LocalDate dateDebut, LocalDate dateFin);

    Consultation creer(Long dossierId, Long rendezVousId, LocalDate date);
    Consultation trouver(Long dossierId, Long consultationId);
    List<Consultation> lister(Long dossierId);
    boolean enregistrerObservation(Long dossierId, Long consultationId, String observation);
    boolean valider(Long dossierId, Long consultationId);
}
