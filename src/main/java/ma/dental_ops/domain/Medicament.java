
package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Medicament {
    private Long id;
    private String nom;
    private String description;
    private String dosage;
    private String forme;
    private Integer stock;
}

