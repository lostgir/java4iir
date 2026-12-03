package ma.dental_ops.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Prix appliqué à l'intervention, conservé indépendamment du catalogue. */
public record LigneFacture(Long interventionId, String designation, int quantite, BigDecimal prixUnitaire) {
    public LigneFacture {
        Objects.requireNonNull(designation, "Désignation obligatoire.");
        Objects.requireNonNull(prixUnitaire, "Prix obligatoire.");
        if (designation.isBlank() || designation.length() > 200 || quantite <= 0 || prixUnitaire.signum() < 0) {
            throw new IllegalArgumentException("Ligne de facture invalide.");
        }
        prixUnitaire = prixUnitaire.setScale(2, RoundingMode.UNNECESSARY);
    }

    public BigDecimal montant() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}
