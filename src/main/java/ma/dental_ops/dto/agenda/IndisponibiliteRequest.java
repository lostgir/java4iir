package ma.dental_ops.dto.agenda;

import java.time.LocalDateTime;

/** Saisie d'une indisponibilité : début inclus, fin exclue. */
public record IndisponibiliteRequest(LocalDateTime debut, LocalDateTime fin, String motif) {
}
