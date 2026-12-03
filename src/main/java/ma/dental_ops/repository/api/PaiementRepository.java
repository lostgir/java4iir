
package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Paiement;

public interface PaiementRepository {

    Paiement save(Paiement paiement);

    Paiement findByFactureId(Long factureId);
}
