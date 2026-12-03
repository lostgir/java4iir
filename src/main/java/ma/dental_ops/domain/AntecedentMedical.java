
package ma.dental_ops.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AntecedentMedical {

    private Long id;
    private Long dossierId;
    private String typeAntecedent;
    private String description;
    private LocalDate dateDebut;
    private String observations;
    private LocalDateTime dateEnregistrement;
}
