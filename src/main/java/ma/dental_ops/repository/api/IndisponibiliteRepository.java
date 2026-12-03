package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Indisponibilite;

import java.time.LocalDateTime;
import java.util.List;

public interface IndisponibiliteRepository {

    Indisponibilite save(Indisponibilite indisponibilite);

    /** Indisponibilités qui chevauchent [debut, fin[, triées par début. */
    List<Indisponibilite> findChevauchant(LocalDateTime debut, LocalDateTime fin);

    Indisponibilite findById(Long id);

    void deleteById(Long id);

    /** Vrai si au moins une indisponibilité chevauche [debut, fin[ (CA-16). */
    default boolean existeChevauchement(LocalDateTime debut, LocalDateTime fin) {
        return !findChevauchant(debut, fin).isEmpty();
    }
}
