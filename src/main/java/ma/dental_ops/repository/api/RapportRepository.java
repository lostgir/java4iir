package ma.dental_ops.repository.api;

import ma.dental_ops.dto.RapportFinancierDTO;

import java.time.LocalDate;
import java.util.List;

/** Données du rapport financier : paiements encaissés et charges d'une période (bornes incluses). */
public interface RapportRepository {

    /** Paiements valides (PAYE) de la période, en lignes de type RECETTE. */
    List<RapportFinancierDTO.Ligne> findRecettes(LocalDate debut, LocalDate fin);

    /** Charges du cabinet de la période, en lignes de type CHARGE. */
    List<RapportFinancierDTO.Ligne> findCharges(LocalDate debut, LocalDate fin);
}
