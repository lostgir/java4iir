
package ma.dental_ops.service.api;

import ma.dental_ops.domain.Acte;
import java.util.List;

public interface ActeService {

    Acte ajouterActe(Acte acte);

    Acte rechercherActe(Long id);

    List<Acte> afficherTousLesActes();

    Acte modifierActe(Acte acte);

    void supprimerActe(Long id);

    /** Actes proposables pour une consultation ou une facture. */
    List<Acte> afficherActesActifs();

    /** Retourne l'acte s'il est actif ; un acte inactif est refusé. */
    Acte exigerActeActif(Long id);
}
