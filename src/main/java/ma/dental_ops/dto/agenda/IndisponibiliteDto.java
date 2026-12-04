package ma.dental_ops.dto.agenda;

import ma.dental_ops.domain.Indisponibilite;

import java.time.LocalDateTime;

public record IndisponibiliteDto(Long id, Long medecinId, LocalDateTime debut, LocalDateTime fin, String motif) {

    public static IndisponibiliteDto depuis(Indisponibilite i) {
        return new IndisponibiliteDto(i.getIdIndisponibilite(), i.getMedecinId(), i.getDebut(), i.getFin(), i.getMotif());
    }
}
