package ma.dental_ops.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Demande de créneau (entrée du service) : planification ou déplacement d'un RDV.
 * patientId : obligatoire pour planifier, ignoré pour un déplacement.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousRequestDTO {
    private Long patientId;
    private LocalDate date;
    private LocalTime heure;
}
