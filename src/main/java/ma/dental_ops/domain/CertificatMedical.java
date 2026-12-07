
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
public class CertificatMedical {

    private Long id;
    private Long consultationId;
    private LocalDate dateCertificat;
    private String motif;
    private Integer dureeRepos;
    /** Période de repos (facultative) : la fin ne peut pas précéder le début. */
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String observations;
}
