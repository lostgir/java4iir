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
public class Consultation {

    private Long idConsultation;
    private Long rendezVousId;
    private LocalDate dateConsultation;
    private Long dossierId;
    private String observations;
    private ma.dental_ops.common.enums.StatutConsultation statut;

    public Consultation(Long idConsultation, Long rendezVousId, LocalDate dateConsultation) {
        this.idConsultation = idConsultation;
        this.rendezVousId = rendezVousId;
        this.dateConsultation = dateConsultation;
        this.statut = ma.dental_ops.common.enums.StatutConsultation.EN_COURS;
    }
}
