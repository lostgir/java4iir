package ma.dental_ops.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Une facture du patient avec ce qui a déjà été payé dessus (sortie). */
@Data
@Builder
public class FactureDTO {
    private Long id;
    /** Numéro attribué par la facturation (FAC-2026-00001). */
    private String numero;
    private Long patientId;
    private LocalDate dateFacture;
    private BigDecimal montantTotal;
    private BigDecimal montantPaye;
    private BigDecimal resteAPayer;
    private String statut;
}
