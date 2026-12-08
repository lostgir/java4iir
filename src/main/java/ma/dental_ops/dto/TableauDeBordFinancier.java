package ma.dental_ops.dto;

import java.math.BigDecimal;

public record TableauDeBordFinancier(long nombrePaiements, Totaux totaux) {
    public record Totaux(BigDecimal recettes, BigDecimal charges) {
        public BigDecimal solde() {
            return recettes.subtract(charges);
        }
    }
}
