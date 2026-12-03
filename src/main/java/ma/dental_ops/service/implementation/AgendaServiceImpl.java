package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.enums.PeriodeAgenda;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Indisponibilite;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.RendezVousDuJour;
import ma.dental_ops.dto.agenda.AgendaJour;
import ma.dental_ops.dto.agenda.DeclarationIndisponibilite;
import ma.dental_ops.dto.agenda.IndisponibiliteDto;
import ma.dental_ops.dto.agenda.IndisponibiliteRequest;
import ma.dental_ops.repository.api.IndisponibiliteRepository;
import ma.dental_ops.repository.api.RendezVousRepository;
import ma.dental_ops.service.api.AgendaService;
import ma.dental_ops.service.api.IndisponibiliteValidator;
import ma.dental_ops.service.shared.exception.ValidationException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class AgendaServiceImpl implements AgendaService {

    /** Statuts qui n'occupent plus de créneau : rien à déplacer. */
    private static final Set<String> STATUTS_LIBRES = Set.of("ANNULE", "ABSENT", "TERMINE");

    private final RendezVousRepository rendezVousRepository;
    private final IndisponibiliteRepository indisponibiliteRepository;
    private final IndisponibiliteValidator validator;

    public AgendaServiceImpl(RendezVousRepository rendezVousRepository,
                             IndisponibiliteRepository indisponibiliteRepository,
                             IndisponibiliteValidator validator) {
        this.rendezVousRepository = Objects.requireNonNull(rendezVousRepository);
        this.indisponibiliteRepository = Objects.requireNonNull(indisponibiliteRepository);
        this.validator = Objects.requireNonNull(validator);
    }

    // ----- CA-15 : consulter l'agenda -----

    @Override
    public List<AgendaJour> getAgenda(PeriodeAgenda periode, LocalDate reference) {
        Session.getInstance().exiger(Droit.GERER_AGENDA);
        LocalDate debut = debutPeriode(periode, reference);
        LocalDate fin = finPeriode(periode, reference);
        List<AgendaJour> jours = new ArrayList<>();
        for (LocalDate jour = debut; !jour.isAfter(fin); jour = jour.plusDays(1)) {
            List<RendezVousDuJour> rdv = rendezVousRepository.findAgendaDuJour(jour);
            if (!rdv.isEmpty()) {
                jours.add(new AgendaJour(jour, rdv));
            }
        }
        return jours;
    }

    @Override
    public List<IndisponibiliteDto> listerIndisponibilites(PeriodeAgenda periode, LocalDate reference) {
        Session.getInstance().exiger(Droit.GERER_AGENDA);
        LocalDateTime debut = debutPeriode(periode, reference).atStartOfDay();
        LocalDateTime fin = finPeriode(periode, reference).plusDays(1).atStartOfDay();
        return indisponibiliteRepository.findChevauchant(debut, fin).stream()
                .map(IndisponibiliteDto::depuis)
                .toList();
    }

    // ----- CA-16 : déclarer une indisponibilité -----

    @Override
    public DeclarationIndisponibilite declarerIndisponibilite(IndisponibiliteRequest demande) {
        Session.getInstance().exiger(Droit.DECLARER_INDISPONIBILITES);
        Map<String, String> erreurs = validator.valider(demande);
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }
        Utilisateur medecin = Session.getInstance().exigerConnexion();
        String motif = demande.motif() == null || demande.motif().isBlank() ? null : demande.motif().trim();

        Indisponibilite enregistree = indisponibiliteRepository.save(Indisponibilite.builder()
                .medecinId(medecin.getIdUtilisateur())
                .debut(demande.debut())
                .fin(demande.fin())
                .motif(motif)
                .build());

        return new DeclarationIndisponibilite(IndisponibiliteDto.depuis(enregistree),
                rendezVousDansLaPeriode(demande.debut(), demande.fin()));
    }

    @Override
    public void supprimerIndisponibilite(Long id) {
        Session.getInstance().exiger(Droit.DECLARER_INDISPONIBILITES);
        if (id == null || indisponibiliteRepository.findById(id) == null) {
            throw new IllegalArgumentException("Indisponibilité introuvable.");
        }
        indisponibiliteRepository.deleteById(id);
    }

    // ----- outils -----

    /** Rendez-vous encore actifs dont le créneau de 30 minutes touche [debut, fin[. */
    private List<AgendaJour> rendezVousDansLaPeriode(LocalDateTime debut, LocalDateTime fin) {
        List<AgendaJour> aDeplacer = new ArrayList<>();
        for (LocalDate jour = debut.toLocalDate(); !jour.isAfter(fin.toLocalDate()); jour = jour.plusDays(1)) {
            List<RendezVousDuJour> concernes = new ArrayList<>();
            for (RendezVousDuJour rdv : rendezVousRepository.findAgendaDuJour(jour)) {
                LocalDateTime rdvDebut = LocalDateTime.of(jour, rdv.heure());
                LocalDateTime rdvFin = rdvDebut.plusMinutes(RendezVousServiceImpl.DUREE_MINUTES);
                boolean chevauche = rdvDebut.isBefore(fin) && rdvFin.isAfter(debut);
                if (chevauche && !STATUTS_LIBRES.contains(rdv.statut())) {
                    concernes.add(rdv);
                }
            }
            if (!concernes.isEmpty()) {
                aDeplacer.add(new AgendaJour(jour, concernes));
            }
        }
        return aDeplacer;
    }

    public static LocalDate debutPeriode(PeriodeAgenda periode, LocalDate reference) {
        Objects.requireNonNull(reference, "La date est obligatoire.");
        return switch (periode == null ? PeriodeAgenda.JOUR : periode) {
            case JOUR -> reference;
            case SEMAINE -> reference.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MOIS -> reference.withDayOfMonth(1);
        };
    }

    public static LocalDate finPeriode(PeriodeAgenda periode, LocalDate reference) {
        Objects.requireNonNull(reference, "La date est obligatoire.");
        return switch (periode == null ? PeriodeAgenda.JOUR : periode) {
            case JOUR -> reference;
            case SEMAINE -> reference.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            case MOIS -> reference.with(TemporalAdjusters.lastDayOfMonth());
        };
    }
}
