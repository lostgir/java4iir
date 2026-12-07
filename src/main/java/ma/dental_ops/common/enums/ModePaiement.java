package ma.dental_ops.common.enums;

/** Modes de paiement acceptés par la table paiement. */
public enum ModePaiement {
    ESPECES("Espèces"),
    CARTE("Carte"),
    VIREMENT("Virement");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
