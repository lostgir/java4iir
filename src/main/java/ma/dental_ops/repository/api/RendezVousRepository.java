package ma.dental_ops.repository.api;

import ma.dental_ops.domain.RendezVous;
import ma.dental_ops.dto.RendezVousDuJour;

import java.time.LocalDate;
import java.util.List;

public interface RendezVousRepository {

    // --- Méthodes existantes pour le dashboard (ne pas supprimer) ---
    long compterRendezVous(LocalDate dateDebut, LocalDate dateFin);

    long compterPatientsRecus(LocalDate dateDebut, LocalDate dateFin);

    long compterRendezVousDuJour(LocalDate date);

    // --- US-05 : planification des rendez-vous ---

    // Planifier un nouveau RDV
    RendezVous save(RendezVous rdv);

    // Mettre à jour (déplacer, confirmer, annuler)
    void update(RendezVous rdv);

    // Récupérer un RDV par son ID
    RendezVous findById(Long id);

    // RDV qui occupent encore un créneau ce jour-là (ni annulés ni absents) : sert au contrôle de chevauchement
    List<RendezVous> findActifsDuJour(LocalDate date);

    // Agenda complet d'une journée, avec le nom du patient
    List<RendezVousDuJour> findAgendaDuJour(LocalDate date);
}
