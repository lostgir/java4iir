package ma.dental_ops.service.api;

import ma.dental_ops.dto.RapportFinancierDTO;
import ma.dental_ops.dto.ResponseDTO;

import java.time.LocalDate;

/** Rapport financier du cabinet : recettes encaissées, charges et solde sur une période (médecin). */
public interface RapportService {

    ResponseDTO<RapportFinancierDTO> genererRapport(LocalDate debut, LocalDate fin);
}
