package ma.dental_ops.service.api;

import ma.dental_ops.domain.Facture;
import ma.dental_ops.dto.ConsultationFacturable;
import java.util.List;

public interface FacturationService {
    Facture generer(Long consultationId);
    Facture consulter(Long factureId);
    Facture valider(Long factureId);
    Facture annuler(Long factureId, String motif);
    List<Facture> lister();
    List<ConsultationFacturable> consultationsValidees();
}
