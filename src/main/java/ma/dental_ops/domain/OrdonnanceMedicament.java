
package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrdonnanceMedicament {
    private Long id;
    private Long ordonnanceId;
    private Long medicamentId;
    private String posologie;
    private String duree;
    private Integer quantite;
}
