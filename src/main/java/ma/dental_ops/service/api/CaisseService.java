package ma.dental_ops.service.api;

import ma.dental_ops.dto.CaisseJourDTO;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.PaiementRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;

import java.time.LocalDate;

/**
 * Caisse : suivi et encaissement des factures.
 * La création, la validation et l'annulation des factures sont faites par la
 * facturation (FacturationService) ; la caisse encaisse les factures VALIDÉES.
 */
public interface CaisseService {

    // BF-31 : situation financière d'un patient (facturé, payé, reste à payer)
    ResponseDTO<SituationFinanciereDTO> getSituationFinanciere(Long patientId);

    // Encaissement d'un paiement sur une facture validée (jamais plus que le reste) — secrétaire uniquement
    ResponseDTO<FactureDTO> encaisserPaiement(PaiementRequestDTO demande);

    // Pilotage : encaissements d'une journée (total, par mode, détail)
    ResponseDTO<CaisseJourDTO> getCaisseDuJour(LocalDate date);
}
