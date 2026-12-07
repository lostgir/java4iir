package ma.dental_ops.service.api;

import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.dto.utilisateur.UtilisateurCreateRequest;
import ma.dental_ops.dto.utilisateur.UtilisateurDto;
import ma.dental_ops.dto.utilisateur.UtilisateurUpdateRequest;

import java.util.List;

/**
 * US-18 : gestion des comptes, des rôles et des paramètres du cabinet par le médecin.
 * Toutes les méthodes exigent le droit GERER_UTILISATEURS (BNF-01),
 * sauf la lecture des paramètres du cabinet.
 * Une saisie refusée lève une ValidationException (erreurs par champ).
 */
public interface GestionComptesService {

    List<UtilisateurDto> listerComptes();

    /** CA-04 : login et e-mail uniques ; mot de passe haché (BCrypt). */
    UtilisateurDto creerCompte(UtilisateurCreateRequest requete);

    /** Modifie identité, contact et rôle ; le nouveau rôle s'applique à la prochaine connexion (CA-06). */
    UtilisateurDto modifierCompte(UtilisateurUpdateRequest requete);

    void activerCompte(Long utilisateurId);

    /** CA-05 : un compte désactivé ne peut plus se connecter ; le dernier médecin actif est protégé. */
    void desactiverCompte(Long utilisateurId);

    void reinitialiserMotDePasse(Long utilisateurId, String nouveauMotDePasse, String confirmation);

    /** Paramètres actuels du cabinet (valeurs vides s'ils n'ont jamais été saisis). */
    CabinetDto getParametresCabinet();

    /** CA-07 : les paramètres du cabinet persistent après redémarrage. */
    CabinetDto enregistrerParametresCabinet(CabinetDto parametres);
}
