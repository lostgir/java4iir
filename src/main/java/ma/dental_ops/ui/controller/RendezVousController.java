package ma.dental_ops.ui.controller;

import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.RendezVousDTO;
import ma.dental_ops.dto.RendezVousDuJour;
import ma.dental_ops.dto.RendezVousRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.service.api.PatientService;
import ma.dental_ops.service.api.RendezVousService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class RendezVousController {
    private final RendezVousService service;
    private final PatientService patientService;

    public RendezVousController(RendezVousService service, PatientService patientService) {
        this.service = Objects.requireNonNull(service);
        this.patientService = Objects.requireNonNull(patientService);
    }

    public List<RendezVousDuJour> agenda(LocalDate date) {
        return service.getAgenda(date);
    }

    public ResponseDTO<RendezVousDTO> planifier(Long patientId, LocalDate date, LocalTime heure) {
        return service.planifierRdv(RendezVousRequestDTO.builder()
                .patientId(patientId).date(date).heure(heure).build());
    }

    public ResponseDTO<RendezVousDTO> deplacer(Long rdvId, LocalDate date, LocalTime heure) {
        return service.deplacerRdv(rdvId, RendezVousRequestDTO.builder()
                .date(date).heure(heure).build());
    }

    public ResponseDTO<RendezVousDTO> confirmer(Long rdvId) {
        return service.confirmerRdv(rdvId);
    }

    public ResponseDTO<RendezVousDTO> annuler(Long rdvId) {
        return service.annulerRdv(rdvId);
    }

    // Patients non archivés correspondant à la recherche, pour choisir à qui donner le RDV
    public List<PatientSecretariatDTO> rechercherPatientsActifs(String terme) {
        return patientService.rechercherPatients(terme, 0, 50).items().stream()
                .filter(p -> !p.isArchive())
                .toList();
    }
}
