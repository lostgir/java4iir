package ma.dental_ops.service.api;

import ma.dental_ops.dto.CaisseJourDTO;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.FactureRequestDTO;
import ma.dental_ops.dto.PaiementRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;

import java.time.LocalDate;

public interface CaisseService {

    // Caisse : situation financière d'un patient (facturé, payé, reste à payer)
    ResponseDTO<SituationFinanciereDTO> getSituationFinanciere(Long patientId);

    // Caisse : création d'une facture (lignes saisies, total calculé) — secrétaire uniquement
    ResponseDTO<FactureDTO> creerFacture(FactureRequestDTO demande);

    // Caisse : encaissement d'un paiement sur une facture (jamais plus que le reste) — secrétaire uniquement
    ResponseDTO<FactureDTO> encaisserPaiement(PaiementRequestDTO demande);

    // Caisse : annulation d'une facture sans paiement — secrétaire uniquement
    ResponseDTO<FactureDTO> annulerFacture(Long factureId);

    // Pilotage : encaissements d'une journée (total, par mode, détail)
    ResponseDTO<CaisseJourDTO> getCaisseDuJour(LocalDate date);
}
