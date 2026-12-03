package ma.dental_ops.dto.cabinet;

import ma.dental_ops.domain.Cabinet;

/** Paramètres du cabinet échangés entre l'écran et le service. */
public record CabinetDto(
        String nom,
        String adresse,
        String telephone,
        String email,
        String logoChemin) {

    public static CabinetDto depuis(Cabinet cabinet) {
        return new CabinetDto(cabinet.getNom(), cabinet.getAdresse(), cabinet.getTelephone(),
                cabinet.getEmail(), cabinet.getLogoChemin());
    }
}
