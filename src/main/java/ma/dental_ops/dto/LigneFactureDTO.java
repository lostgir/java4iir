package ma.dental_ops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Une ligne de facture saisie à la caisse (entrée) : acte ou prestation, quantité, prix unitaire. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneFactureDTO {
    private String designation;
    private int quantite;
    private BigDecimal prixUnitaire;
}
