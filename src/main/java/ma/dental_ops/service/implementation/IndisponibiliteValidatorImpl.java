package ma.dental_ops.service.implementation;

import ma.dental_ops.dto.agenda.IndisponibiliteRequest;
import ma.dental_ops.service.api.IndisponibiliteValidator;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class IndisponibiliteValidatorImpl implements IndisponibiliteValidator {

    public static final int MOTIF_MAX = 255;
    public static final long DUREE_MAX_JOURS = 31;

    private final Clock clock;

    public IndisponibiliteValidatorImpl() {
        this(Clock.systemDefaultZone());
    }

    /** Horloge injectable pour les tests. */
    public IndisponibiliteValidatorImpl(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Map<String, String> valider(IndisponibiliteRequest d) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        LocalDateTime debut = d == null ? null : d.debut();
        LocalDateTime fin = d == null ? null : d.fin();

        if (debut == null) {
            erreurs.put(CHAMP_DEBUT, "La date de début est obligatoire.");
        }
        if (fin == null) {
            erreurs.put(CHAMP_FIN, "La date de fin est obligatoire.");
        }
        if (debut != null && fin != null) {
            if (!fin.isAfter(debut)) {
                erreurs.put(CHAMP_FIN, "La fin doit être après le début.");
            } else if (Duration.between(debut, fin).toDays() > DUREE_MAX_JOURS) {
                erreurs.put(CHAMP_FIN, "Une indisponibilité ne peut pas dépasser " + DUREE_MAX_JOURS + " jours.");
            } else if (!fin.isAfter(LocalDateTime.now(clock))) {
                erreurs.put(CHAMP_FIN, "La période est déjà passée.");
            }
        }
        if (d != null && d.motif() != null && d.motif().trim().length() > MOTIF_MAX) {
            erreurs.put(CHAMP_MOTIF, "Le motif ne doit pas dépasser " + MOTIF_MAX + " caractères.");
        }
        return erreurs;
    }
}
