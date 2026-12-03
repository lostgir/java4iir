package ma.dental_ops.repository.api;

import ma.dental_ops.dto.FactureDTO;

import java.util.List;

public interface FactureRepository {

    // Caisse : factures d'un patient avec le montant déjà payé sur chacune (paiements PAYE)
    List<FactureDTO> findFacturesAvecPaiements(Long patientId);
}
