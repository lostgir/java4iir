
package ma.dental_ops.domain;

public class Allergie {

    private Long idAllergie;
    private String nom;
    private String description;
    private String severite;
    private String observations;

    public Allergie() {
    }

    public Allergie(Long idAllergie, String nom, String description,
                    String severite, String observations) {
        this.idAllergie = idAllergie;
        this.nom = nom;
        this.description = description;
        this.severite = severite;
        this.observations = observations;
    }

    public Long getIdAllergie() {
        return idAllergie;
    }

    public void setIdAllergie(Long idAllergie) {
        this.idAllergie = idAllergie;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSeverite() {
        return severite;
    }

    public void setSeverite(String severite) {
        this.severite = severite;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }
}
