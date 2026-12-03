package ma.dental_ops.service.implementation;

import ma.dental_ops.service.api.LoginFormValidator;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Regles de saisie du formulaire de connexion (E-07). Utilisee par
 * l'ecran (erreurs par champ) et par AuthService (aucune requete en base
 * pour une saisie invalide).
 */
public class LoginFormValidatorImpl implements LoginFormValidator {

    public static final int IDENTIFIANT_MAX = 150;
    /** BCrypt n'utilise que les 72 premiers octets d'un mot de passe. */
    public static final int MOT_DE_PASSE_MAX_OCTETS = 72;

    public static final String IDENTIFIANT_OBLIGATOIRE =
            "Veuillez saisir votre identifiant ou votre adresse e-mail.";
    public static final String IDENTIFIANT_TROP_LONG =
            "L'identifiant ne doit pas dépasser 150 caractères.";
    public static final String MOT_DE_PASSE_OBLIGATOIRE =
            "Veuillez saisir votre mot de passe.";
    public static final String MOT_DE_PASSE_TROP_LONG =
            "Le mot de passe ne doit pas dépasser 72 caractères.";

    @Override
    public Map<String, String> valider(String identifiant, String motDePasse) {
        Map<String, String> erreurs = new LinkedHashMap<>();

        if (identifiant == null || identifiant.isBlank()) {
            erreurs.put(CHAMP_IDENTIFIANT, IDENTIFIANT_OBLIGATOIRE);
        } else if (identifiant.trim().length() > IDENTIFIANT_MAX) {
            erreurs.put(CHAMP_IDENTIFIANT, IDENTIFIANT_TROP_LONG);
        }

        if (motDePasse == null || motDePasse.isEmpty()) {
            erreurs.put(CHAMP_MOT_DE_PASSE, MOT_DE_PASSE_OBLIGATOIRE);
        } else if (motDePasse.getBytes(StandardCharsets.UTF_8).length > MOT_DE_PASSE_MAX_OCTETS) {
            erreurs.put(CHAMP_MOT_DE_PASSE, MOT_DE_PASSE_TROP_LONG);
        }

        return Collections.unmodifiableMap(erreurs);
    }
}
