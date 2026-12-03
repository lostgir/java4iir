package ma.dental_ops.service.api;

import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;

public interface CaisseService {

    // Caisse : situation financière d'un patient (facturé, payé, reste à payer)
    ResponseDTO<SituationFinanciereDTO> getSituationFinanciere(Long patientId);
}
