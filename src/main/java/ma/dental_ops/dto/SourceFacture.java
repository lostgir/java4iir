package ma.dental_ops.dto;

import ma.dental_ops.domain.LigneFacture;
import java.util.List;

public record SourceFacture(Long patientId, String patientNom, String statutConsultation,
                            List<LigneFacture> lignes) {
    public SourceFacture { lignes = List.copyOf(lignes); }
}
