package ma.dental_ops.dto.utilisateur;

import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.domain.Utilisateur;

/** Compte affiché à l'écran : ne contient JAMAIS le mot de passe ni son hachage. */
public record UtilisateurDto(
        Long id,
        String nom,
        String prenom,
        String login,
        String email,
        String telephone,
        StatutUtilisateur role,
        boolean actif) {

    public static UtilisateurDto depuis(Utilisateur utilisateur) {
        return new UtilisateurDto(
                utilisateur.getIdUtilisateur(),
                utilisateur.getNomUtilisateur(),
                utilisateur.getPrenomUtilisateur(),
                utilisateur.getLogin(),
                utilisateur.getEmail(),
                utilisateur.getTelephone(),
                utilisateur.getStatutUtilisateur(),
                utilisateur.isActif());
    }

    public String nomComplet() {
        return (prenom == null ? "" : prenom + " ") + (nom == null ? "" : nom);
    }
}
