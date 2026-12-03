
package ma.dental_ops.service.implementation;

import ma.dental_ops.domain.Paiement;
import ma.dental_ops.repository.api.PaiementRepository;
import ma.dental_ops.service.api.PaiementService;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaiementServiceImpl implements PaiementService {

    private final PaiementRepository paiementRepository;

    public PaiementServiceImpl(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    @Override
    public Paiement encaisserPaiement(Paiement paiement) {

        if (paiement == null) {
            throw new IllegalArgumentException("Paiement obligatoire");
        }

        if (paiement.getFactureId() == null ||
                paiement.getFactureId() <= 0) {
            throw new IllegalArgumentException("Facture invalide");
        }

        if (paiement.getMontant() == null ||
                paiement.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être positif"
            );
        }

        if (paiement.getDatePaiement() == null) {
            paiement.setDatePaiement(LocalDate.now());
        }

        if (paiement.getModePaiement() == null ||
                !paiement.getModePaiement().matches(
                        "ESPECES|CARTE|VIREMENT")) {
            throw new IllegalArgumentException(
                    "Mode de paiement invalide"
            );
        }

        Paiement existant =
                paiementRepository.findByFactureId(paiement.getFactureId());

        if (existant != null &&
                "PAYE".equals(existant.getStatut())) {
            throw new IllegalStateException(
                    "Cette facture possède déjà un paiement"
            );
        }

        paiement.setStatut("PAYE");

        return paiementRepository.save(paiement);
    }

    @Override
    public Paiement consulterPaiement(Long factureId) {

        if (factureId == null || factureId <= 0) {
            throw new IllegalArgumentException("Identifiant invalide");
        }

        return paiementRepository.findByFactureId(factureId);
    }
}
