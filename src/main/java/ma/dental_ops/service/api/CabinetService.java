package ma.dental_ops.service.api;

import ma.dental_ops.dto.cabinet.CabinetDto;

/** US-18 / CA-07 : paramètres du cabinet. */
public interface CabinetService {

    /** Paramètres actuels (valeurs vides s'ils n'ont jamais été saisis). */
    CabinetDto getParametres();

    /** Réservé au médecin ; les paramètres persistent après redémarrage. */
    CabinetDto enregistrerParametres(CabinetDto parametres);
}
