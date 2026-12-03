
package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Ordonnance {
    private Long id;
    private Long consultationId;
    private LocalDate dateOrdonnance;
    private String instructions;
}
