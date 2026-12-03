package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Cabinet;

/** Paramètres du cabinet (une seule ligne, US-18 / CA-07). */
public interface CabinetRepository {

    /** Paramètres enregistrés, ou null s'ils n'ont jamais été saisis. */
    Cabinet find();

    /** Crée ou remplace les paramètres du cabinet. */
    void save(Cabinet cabinet);
}
