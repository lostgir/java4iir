package ma.dental_ops.ui.controller;

import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.service.api.CaisseService;

import java.util.Objects;

public class CaisseController {
    private final CaisseService service;

    public CaisseController(CaisseService service) {
        this.service = Objects.requireNonNull(service);
    }

    public ResponseDTO<SituationFinanciereDTO> situationFinanciere(Long patientId) {
        return service.getSituationFinanciere(patientId);
    }
}
