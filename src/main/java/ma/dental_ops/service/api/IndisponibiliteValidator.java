package ma.dental_ops.service.api;

import ma.dental_ops.dto.agenda.IndisponibiliteRequest;

import java.util.Map;

/** Règles de saisie d'une indisponibilité (US-04). */
public interface IndisponibiliteValidator {

    String CHAMP_DEBUT = "debut";
    String CHAMP_FIN = "fin";
    String CHAMP_MOTIF = "motif";

    /** Erreurs par champ, vide si la saisie est valide. */
    Map<String, String> valider(IndisponibiliteRequest demande);
}
