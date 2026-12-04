package ma.dental_ops.common.enums;

/** Vues de l'agenda (US-04 / CA-15). */
public enum PeriodeAgenda {
    JOUR("Jour"),
    SEMAINE("Semaine"),
    MOIS("Mois");

    private final String libelle;

    PeriodeAgenda(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
