package ma.dental_ops.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Rapport financier d'une période : recettes (paiements encaissés), charges et solde. */
@Data
@Builder
public class RapportFinancierDTO {
    private LocalDate debut;
    private LocalDate fin;
    private BigDecimal totalRecettes;
    private BigDecimal totalCharges;
    private BigDecimal solde;
    /** Recettes et charges mêlées, de la plus récente à la plus ancienne. */
    private List<Ligne> lignes;

    /** Une ligne du rapport. type : RECETTE ou CHARGE. */
    public record Ligne(String type, String description, LocalDate date, BigDecimal montant) {
    }
}
