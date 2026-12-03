package ma.dental_ops.repository.api;

import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.LigneFactureDTO;
import ma.dental_ops.dto.PaiementDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface FactureRepository {

    // Caisse : factures d'un patient avec le montant déjà payé sur chacune (paiements PAYE)
    List<FactureDTO> findFacturesAvecPaiements(Long patientId);

    // Une facture avec le montant déjà payé ; null si elle n'existe pas
    FactureDTO findFactureAvecPaiements(Long factureId);

    // Crée la facture et ses lignes dans une seule transaction ; renvoie l'id de la facture
    Long creerFacture(Long patientId, LocalDate dateFacture, BigDecimal montantTotal, List<LigneFactureDTO> lignes);

    /**
     * Enregistre un paiement dans une transaction : la facture est verrouillée, le montant
     * ne peut pas dépasser le reste, et la facture passe à PAYEE quand elle est soldée.
     */
    void enregistrerPaiement(Long factureId, BigDecimal montant, LocalDate datePaiement, String modePaiement);

    void updateStatut(Long factureId, String statut);

    // Paiements valides (PAYE) d'une journée, avec le nom du patient
    List<PaiementDTO> findPaiementsDuJour(LocalDate date);
}
