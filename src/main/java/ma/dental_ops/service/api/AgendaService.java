package ma.dental_ops.service.api;

import ma.dental_ops.common.enums.PeriodeAgenda;
import ma.dental_ops.dto.agenda.AgendaJour;
import ma.dental_ops.dto.agenda.DeclarationIndisponibilite;
import ma.dental_ops.dto.agenda.IndisponibiliteDto;
import ma.dental_ops.dto.agenda.IndisponibiliteRequest;

import java.time.LocalDate;
import java.util.List;

/**
 * US-04 : consulter l'agenda et déclarer les indisponibilités.
 * La consultation exige GERER_AGENDA ; la déclaration et la suppression
 * exigent DECLARER_INDISPONIBILITES (médecin).
 */
public interface AgendaService {

    /** CA-15 : les rendez-vous de la période (jour, semaine du lundi au dimanche, ou mois) qui contient la date. */
    List<AgendaJour> getAgenda(PeriodeAgenda periode, LocalDate reference);

    /** Indisponibilités qui touchent la période. */
    List<IndisponibiliteDto> listerIndisponibilites(PeriodeAgenda periode, LocalDate reference);

    /**
     * CA-16 : enregistre l'indisponibilité ; tout nouveau rendez-vous sur la période
     * sera refusé. Renvoie les rendez-vous déjà pris qu'il faut déplacer.
     */
    DeclarationIndisponibilite declarerIndisponibilite(IndisponibiliteRequest demande);

    void supprimerIndisponibilite(Long id);
}
