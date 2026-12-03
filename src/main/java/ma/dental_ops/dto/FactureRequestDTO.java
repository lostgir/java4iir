package ma.dental_ops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Demande de création d'une facture pour un patient (entrée). Le total est calculé par le service. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FactureRequestDTO {
    private Long patientId;
    private List<LigneFactureDTO> lignes;
}
