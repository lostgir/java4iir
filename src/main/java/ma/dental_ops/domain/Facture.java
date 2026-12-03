package ma.dental_ops.domain;

import ma.dental_ops.common.enums.StatutFacture;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Instantané immuable utilisé aussi pour les réimpressions. */
public record Facture(Long id, String numero, Long consultationId, Long patientId, String patientNom,
                      LocalDate date, BigDecimal total, StatutFacture statut, String motifAnnulation,
                      LocalDateTime dateValidation, List<LigneFacture> lignes) {
    public Facture {
        lignes = List.copyOf(lignes);
    }
}
