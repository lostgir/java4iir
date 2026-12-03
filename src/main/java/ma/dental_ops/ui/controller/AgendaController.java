package ma.dental_ops.ui.controller;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.enums.PeriodeAgenda;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.dto.agenda.AgendaJour;
import ma.dental_ops.dto.agenda.DeclarationIndisponibilite;
import ma.dental_ops.dto.agenda.IndisponibiliteDto;
import ma.dental_ops.dto.agenda.IndisponibiliteRequest;
import ma.dental_ops.service.api.AgendaService;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** US-04 : relie l'écran Agenda (E-08) au service. */
public class AgendaController {

    private final AgendaService agendaService;

    public AgendaController(AgendaService agendaService) {
        this.agendaService = Objects.requireNonNull(agendaService);
    }

    public List<AgendaJour> getAgenda(PeriodeAgenda periode, LocalDate reference) {
        return agendaService.getAgenda(periode, reference);
    }

    public List<IndisponibiliteDto> listerIndisponibilites(PeriodeAgenda periode, LocalDate reference) {
        return agendaService.listerIndisponibilites(periode, reference);
    }

    public DeclarationIndisponibilite declarerIndisponibilite(IndisponibiliteRequest demande) {
        return agendaService.declarerIndisponibilite(demande);
    }

    public void supprimerIndisponibilite(Long id) {
        agendaService.supprimerIndisponibilite(id);
    }

    /** Sert seulement à afficher ou masquer les boutons : le service vérifie toujours le droit. */
    public boolean peutDeclarer() {
        return Session.getInstance().peut(Droit.DECLARER_INDISPONIBILITES);
    }
}
