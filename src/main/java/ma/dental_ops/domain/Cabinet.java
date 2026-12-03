package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Paramètres du cabinet (une seule ligne en base, US-18 / CA-07). */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Cabinet {

    private String nom;
    private String adresse;
    private String telephone;
    private String email;
    private String logoChemin;
}
