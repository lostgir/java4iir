package ma.dental_ops.service.api;

import java.util.Map;

/**
 * Validation de la requete de connexion (use case « Valider la requete de
 * connexion », extension « Afficher les erreurs par champ »).
 */
public interface LoginFormValidator {

    /** Nom du champ identifiant (login ou adresse e-mail). */
    String CHAMP_IDENTIFIANT = "identifiant";

    /** Nom du champ mot de passe. */
    String CHAMP_MOT_DE_PASSE = "motDePasse";

    /**
     * Valide la saisie de l'ecran de connexion.
     *
     * @return les erreurs par champ, dans l'ordre du formulaire ; vide si la saisie est valide.
     */
    Map<String, String> valider(String identifiant, String motDePasse);

    default boolean estValide(String identifiant, String motDePasse) {
        return valider(identifiant, motDePasse).isEmpty();
    }
}
