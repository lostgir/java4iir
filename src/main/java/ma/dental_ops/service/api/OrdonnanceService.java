
package ma.dental_ops.service.api;

import ma.dental_ops.domain.Ordonnance;
import ma.dental_ops.domain.OrdonnanceMedicament;

import java.util.List;

public interface OrdonnanceService {

    Ordonnance creerOrdonnance(
            Ordonnance ordonnance,
            List<OrdonnanceMedicament> medicaments
    );

    List<Ordonnance> afficherOrdonnances();

    List<OrdonnanceMedicament> afficherMedicaments(Long ordonnanceId);

    void supprimerOrdonnance(Long id);
}
