package ma.dental_ops.dto.agenda;

import java.util.List;

/**
 * Résultat de la déclaration (CA-16) : l'indisponibilité enregistrée et les
 * rendez-vous déjà pris sur la période, à déplacer.
 */
public record DeclarationIndisponibilite(IndisponibiliteDto indisponibilite, List<AgendaJour> rendezVousADeplacer) {

    public int nombreADeplacer() {
        return rendezVousADeplacer.stream().mapToInt(j -> j.rendezVous().size()).sum();
    }
}
