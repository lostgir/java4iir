package ma.dental_ops.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/** Rendez-vous renvoyé par le service (sortie). */
@Data
@Builder
public class RendezVousDTO {
    private Long id;
    private Long patientId;
    private LocalDate date;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String statut;
}
