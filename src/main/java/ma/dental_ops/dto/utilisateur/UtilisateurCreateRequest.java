package ma.dental_ops.dto.utilisateur;

import ma.dental_ops.common.enums.StatutUtilisateur;

/**
 * Données saisies par le médecin pour créer un compte.
 * {@code specialite} et {@code numeroOrdre} ne servent que pour un médecin.
 */
public record UtilisateurCreateRequest(
        String nom,
        String prenom,
        String login,
        String email,
        String telephone,
        String motDePasse,
        String confirmationMotDePasse,
        StatutUtilisateur role,
        String specialite,
        String numeroOrdre) {
}
