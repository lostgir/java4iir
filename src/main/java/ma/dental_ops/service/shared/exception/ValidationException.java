package ma.dental_ops.service.shared.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Saisie refusée par un service, avec un message par champ
 * (use case « Afficher les erreurs par champ »).
 */
public class ValidationException extends RuntimeException {

    private final Map<String, String> erreurs;

    public ValidationException(Map<String, String> erreurs) {
        super(String.join(" ", erreurs.values()));
        this.erreurs = Collections.unmodifiableMap(new LinkedHashMap<>(erreurs));
    }

    public static ValidationException surChamp(String champ, String message) {
        return new ValidationException(Map.of(champ, message));
    }

    /** Erreurs par champ, dans l'ordre du formulaire. */
    public Map<String, String> getErreurs() {
        return erreurs;
    }
}
