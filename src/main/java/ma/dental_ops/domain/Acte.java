
package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Acte {

    private Long id;
    private String libelle;
    private String description;
    private BigDecimal prix;
    private Integer dureeMinutes;
    /** Un acte inactif reste dans l'historique mais ne peut plus être utilisé. */
    @Builder.Default
    private Boolean actif = Boolean.TRUE;
}
