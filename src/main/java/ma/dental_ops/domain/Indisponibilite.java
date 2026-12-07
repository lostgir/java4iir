package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Période pendant laquelle le médecin ne reçoit pas de rendez-vous (US-04 / CA-16). */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Indisponibilite {

    private Long idIndisponibilite;
    private Long medecinId;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private String motif;
}
