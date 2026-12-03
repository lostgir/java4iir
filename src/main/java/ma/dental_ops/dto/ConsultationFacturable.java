package ma.dental_ops.dto;

import java.time.LocalDate;

public record ConsultationFacturable(Long id, String patient, LocalDate date) {
    @Override public String toString() {
        return patient + " — consultation " + id + " du " + date;
    }
}
