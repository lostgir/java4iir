package ma.dental_ops.ui.controller;

import ma.dental_ops.dto.RapportFinancierDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.service.api.RapportService;

import java.time.LocalDate;
import java.util.Objects;

public class RapportController {

    private final RapportService service;

    public RapportController(RapportService service) {
        this.service = Objects.requireNonNull(service);
    }

    public ResponseDTO<RapportFinancierDTO> rapport(LocalDate debut, LocalDate fin) {
        return service.genererRapport(debut, fin);
    }
}
