package ma.dental_ops.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** Situation financière d'un patient : totaux et détail des factures (sortie). */
@Data
@Builder
public class SituationFinanciereDTO {
    private Long patientId;
    private String nom;
    private String prenom;
    /** Somme des factures non annulées. */
    private BigDecimal totalFacture;
    /** Somme des paiements valides (statut PAYE) sur ces factures. */
    private BigDecimal totalPaye;
    private BigDecimal resteAPayer;
    private int nombreFacturesImpayees;
    private List<FactureDTO> factures;
}
