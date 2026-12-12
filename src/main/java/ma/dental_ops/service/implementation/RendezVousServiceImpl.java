package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.domain.RendezVous;
import ma.dental_ops.dto.RendezVousDTO;
import ma.dental_ops.dto.RendezVousDuJour;
import ma.dental_ops.dto.RendezVousRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.repository.api.IndisponibiliteRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.repository.api.RendezVousRepository;
import ma.dental_ops.service.api.RendezVousService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class RendezVousServiceImpl implements RendezVousService {

    /** Durée d'un rendez-vous : la table rendez_vous ne stocke que l'heure de début. */
    public static final int DUREE_MINUTES = 30;
    /** Premier et dernier créneau possibles dans la journée. */
    public static final LocalTime OUVERTURE = LocalTime.of(8, 0);
    public static final LocalTime DERNIER_CRENEAU = LocalTime.of(19, 30);

    private final RendezVousRepository rendezVousRepository;
    private final PatientRepository patientRepository;
    /** US-04 / CA-16 : peut être null (aucun contrôle d'indisponibilité). */
    private final IndisponibiliteRepository indisponibiliteRepository;

    public RendezVousServiceImpl(RendezVousRepository rendezVousRepository, PatientRepository patientRepository) {
        this(rendezVousRepository, patientRepository, null);
    }

    public RendezVousServiceImpl(RendezVousRepository rendezVousRepository, PatientRepository patientRepository,
                                 IndisponibiliteRepository indisponibiliteRepository) {
        this.rendezVousRepository = Objects.requireNonNull(rendezVousRepository);
        this.patientRepository = Objects.requireNonNull(patientRepository);
        this.indisponibiliteRepository = indisponibiliteRepository;
    }

    @Override
    public ResponseDTO<RendezVousDTO> planifierRdv(RendezVousRequestDTO demande) {
        try {
            Session.getInstance().exiger(Droit.GERER_AGENDA);
            if (demande == null || demande.getPatientId() == null) {
                return ResponseDTO.echec("Le patient est obligatoire.");
            }
            LocalDate date = demande.getDate();
            LocalTime heure = validerCreneau(date, demande.getHeure());

            // Le patient doit exister et ne pas être archivé
            Patient patient = patientRepository.findById(demande.getPatientId());
            if (patient == null) {
                return ResponseDTO.echec("Patient introuvable.");
            }
            if (patient.isArchive()) {
                return ResponseDTO.echec("Ce patient est archivé : impossible de lui donner un rendez-vous.");
            }

            // Pas de chevauchement avec un autre RDV (CA-18)
            verifierChevauchement(date, heure, null);
            verifierDisponibilite(date, heure);

            RendezVous rdv = RendezVous.builder()
                    .patientId(demande.getPatientId())
                    .dateRendezVous(date)
                    .heureRendezVous(heure)
                    .statut("PLANIFIE")
                    .build();
            rdv = rendezVousRepository.save(rdv);
            return ResponseDTO.succes(versDTO(rdv), "Rendez-vous planifié le " + date + " à " + heure + ".");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    @Override
    public ResponseDTO<RendezVousDTO> deplacerRdv(Long rdvId, RendezVousRequestDTO nouveauCreneau) {
        try {
            Session.getInstance().exiger(Droit.GERER_AGENDA);
            RendezVous rdv = trouverModifiable(rdvId);
            if (nouveauCreneau == null) {
                return ResponseDTO.echec("La date et l'heure sont obligatoires.");
            }
            LocalDate date = nouveauCreneau.getDate();
            LocalTime heure = validerCreneau(date, nouveauCreneau.getHeure());

            // On ignore le RDV lui-même : il libère son ancien créneau
            verifierChevauchement(date, heure, rdv.getIdRendezVous());
            verifierDisponibilite(date, heure);

            rdv.setDateRendezVous(date);
            rdv.setHeureRendezVous(heure);
            rendezVousRepository.update(rdv);
            return ResponseDTO.succes(versDTO(rdv), "Rendez-vous déplacé au " + date + " à " + heure + ".");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    @Override
    public ResponseDTO<RendezVousDTO> confirmerRdv(Long rdvId) {
        return changerStatut(rdvId, "CONFIRME", "Rendez-vous confirmé.");
    }

    @Override
    public ResponseDTO<RendezVousDTO> annulerRdv(Long rdvId) {
        return changerStatut(rdvId, "ANNULE", "Rendez-vous annulé.");
    }

    @Override
    public List<RendezVousDuJour> getAgenda(LocalDate date) {
        Session.getInstance().exiger(Droit.GERER_AGENDA);
        Objects.requireNonNull(date, "La date est obligatoire");
        return List.copyOf(rendezVousRepository.findAgendaDuJour(date));
    }

    private ResponseDTO<RendezVousDTO> changerStatut(Long rdvId, String statut, String message) {
        try {
            Session.getInstance().exiger(Droit.GERER_AGENDA);
            RendezVous rdv = trouverModifiable(rdvId);
            rdv.setStatut(statut);
            rendezVousRepository.update(rdv);
            return ResponseDTO.succes(versDTO(rdv), message);
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    // Seuls les RDV encore à venir (planifiés ou confirmés) peuvent être déplacés, confirmés ou annulés.
    private RendezVous trouverModifiable(Long rdvId) {
        if (rdvId == null || rdvId <= 0) {
            throw new IllegalArgumentException("Identifiant de rendez-vous invalide.");
        }
        RendezVous rdv = rendezVousRepository.findById(rdvId);
        if (rdv == null) {
            throw new IllegalArgumentException("Rendez-vous introuvable.");
        }
        if (!"PLANIFIE".equals(rdv.getStatut()) && !"CONFIRME".equals(rdv.getStatut())) {
            throw new IllegalStateException("Ce rendez-vous est " + rdv.getStatut()
                    + " : seul un rendez-vous planifié ou confirmé peut être modifié.");
        }
        return rdv;
    }

    private LocalTime validerCreneau(LocalDate date, LocalTime heure) {
        if (date == null || heure == null) {
            throw new IllegalArgumentException("La date et l'heure sont obligatoires.");
        }
        heure = heure.withSecond(0).withNano(0);
        if (LocalDateTime.of(date, heure).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Impossible de placer un rendez-vous dans le passé.");
        }
        if (heure.isBefore(OUVERTURE) || heure.isAfter(DERNIER_CRENEAU)) {
            throw new IllegalArgumentException("Les rendez-vous sont possibles de " + OUVERTURE
                    + " à " + DERNIER_CRENEAU + ".");
        }
        return heure;
    }

    // Deux RDV de DUREE_MINUTES se chevauchent si leurs débuts sont à moins de DUREE_MINUTES d'écart.
    private void verifierChevauchement(LocalDate date, LocalTime heure, Long rdvIgnore) {
        for (RendezVous existant : rendezVousRepository.findActifsDuJour(date)) {
            if (existant.getIdRendezVous().equals(rdvIgnore)) {
                continue;
            }
            long ecart = Math.abs(Duration.between(existant.getHeureRendezVous(), heure).toMinutes());
            if (ecart < DUREE_MINUTES) {
                LocalTime debut = existant.getHeureRendezVous();
                throw new IllegalStateException("Créneau déjà occupé : un rendez-vous existe de "
                        + debut + " à " + debut.plusMinutes(DUREE_MINUTES) + ".");
            }
        }
    }

    // US-04 / CA-16 : aucun rendez-vous pendant une indisponibilité du médecin.
    private void verifierDisponibilite(LocalDate date, LocalTime heure) {
        if (indisponibiliteRepository == null) {
            return;
        }
        LocalDateTime debut = LocalDateTime.of(date, heure);
        if (indisponibiliteRepository.existeChevauchement(debut, debut.plusMinutes(DUREE_MINUTES))) {
            throw new IllegalStateException("Le médecin est indisponible sur ce créneau.");
        }
    }

    private static RendezVousDTO versDTO(RendezVous rdv) {
        return RendezVousDTO.builder()
                .id(rdv.getIdRendezVous())
                .patientId(rdv.getPatientId())
                .date(rdv.getDateRendezVous())
                .heureDebut(rdv.getHeureRendezVous())
                .heureFin(rdv.getHeureRendezVous().plusMinutes(DUREE_MINUTES))
                .statut(rdv.getStatut())
                .build();
    }
}
