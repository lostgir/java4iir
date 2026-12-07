package ma.dental_ops.dto.agenda;

import ma.dental_ops.dto.RendezVousDuJour;

import java.time.LocalDate;
import java.util.List;

/** Les rendez-vous d'une journée de l'agenda. */
public record AgendaJour(LocalDate date, List<RendezVousDuJour> rendezVous) {
}
