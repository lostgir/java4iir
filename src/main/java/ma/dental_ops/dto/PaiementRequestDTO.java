package ma.dental_ops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Demande d'encaissement sur une facture (entrée). modePaiement : ESPECES, CARTE ou VIREMENT. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaiementRequestDTO {
    private Long factureId;
    private BigDecimal montant;
    private String modePaiement;
    /** true : la secrétaire a confirmé un paiement identique déjà saisi aujourd'hui (US-13). */
    private boolean confirmerDoublon;

    public PaiementRequestDTO(Long factureId, BigDecimal montant, String modePaiement) {
        this(factureId, montant, modePaiement, false);
    }
}
