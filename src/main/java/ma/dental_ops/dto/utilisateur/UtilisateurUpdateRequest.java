package ma.dental_ops.dto.utilisateur;

import ma.dental_ops.common.enums.StatutUtilisateur;

/** Modification d'un compte par le médecin (le login ne change pas). */
public record UtilisateurUpdateRequest(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        StatutUtilisateur role) {
}
