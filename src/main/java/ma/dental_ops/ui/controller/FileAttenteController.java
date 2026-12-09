package ma.dental_ops.ui.controller;

import ma.dental_ops.dto.PatientEnAttente;
import ma.dental_ops.dto.RendezVousDuJour;
import ma.dental_ops.service.api.FileAttenteService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class FileAttenteController {
    private final FileAttenteService service;

    public FileAttenteController(FileAttenteService service) {
        this.service = Objects.requireNonNull(service);
    }

    public List<RendezVousDuJour> getRendezVousDuJour(LocalDate jour) {
        return service.getRendezVousDuJour(jour);
    }

    public List<PatientEnAttente> getFileAttente(LocalDate jour) {
        return service.getFileAttente(jour);
    }

    public void enregistrerArrivee(long id, LocalDate jour) {
        service.enregistrerArrivee(id, jour);
    }

    public void marquerAbsent(long id, LocalDate jour) {
        service.marquerAbsent(id, jour);
    }

    public void passerEnCours(long id, LocalDate jour) {
        service.passerEnCours(id, jour);
    }
}
