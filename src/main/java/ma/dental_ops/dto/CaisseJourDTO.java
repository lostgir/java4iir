package ma.dental_ops.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Encaissements d'une journée (sortie, calculée, jamais stockée). */
@Data
@Builder
public class CaisseJourDTO {
    private LocalDate date;
    private BigDecimal totalEncaisse;
    private int nombrePaiements;
    /** Total par mode de paiement (ESPECES, CARTE, VIREMENT), toujours dans cet ordre. */
    private Map<String, BigDecimal> totalParMode;
    private List<PaiementDTO> paiements;
}
