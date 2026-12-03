
package ma.dental_ops.service.api;

import ma.dental_ops.domain.Paiement;

public interface PaiementService {

    Paiement encaisserPaiement(Paiement paiement);

    Paiement consulterPaiement(Long factureId);
}
