package ma.dental_ops.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Un paiement encaissé, avec le patient concerné (sortie). */
@Data
@Builder
public class PaiementDTO {
    private Long id;
    private Long factureId;
    private String numeroFacture;
    private Long patientId;
    private String patient;
    private LocalDate datePaiement;
    private BigDecimal montant;
    private String modePaiement;
}
