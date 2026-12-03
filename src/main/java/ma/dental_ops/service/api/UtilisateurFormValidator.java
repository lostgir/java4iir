package ma.dental_ops.service.api;

import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.dto.utilisateur.UtilisateurCreateRequest;
import ma.dental_ops.dto.utilisateur.UtilisateurUpdateRequest;

import java.util.Map;

/**
 * Règles de saisie des comptes et des paramètres du cabinet (US-18). Chaque méthode renvoie les erreurs
 * par champ, dans l'ordre du formulaire ; une map vide = saisie valide.
 */
public interface UtilisateurFormValidator {

    String CHAMP_NOM = "nom";
    String CHAMP_PRENOM = "prenom";
    String CHAMP_LOGIN = "login";
    String CHAMP_EMAIL = "email";
    String CHAMP_TELEPHONE = "telephone";
    String CHAMP_ROLE = "role";
    String CHAMP_MOT_DE_PASSE = "motDePasse";
    String CHAMP_CONFIRMATION = "confirmation";
    String CHAMP_COMPTE = "compte";
    String CHAMP_ADRESSE = "adresse";
    String CHAMP_LOGO = "logo";

    Map<String, String> validerCreation(UtilisateurCreateRequest requete);

    Map<String, String> validerModification(UtilisateurUpdateRequest requete);

    /** Règles d'un nouveau mot de passe (création ou réinitialisation). */
    Map<String, String> validerMotDePasse(String motDePasse, String confirmation);

    /** CA-07 : nom obligatoire, formats du téléphone et de l'e-mail. */
    Map<String, String> validerCabinet(CabinetDto parametres);
}
