package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.repository.api.RendezVousRepository;
import ma.dental_ops.repository.api.ConsultationRepository;
import ma.dental_ops.service.api.DashboardService;

import java.time.LocalDate;

public class DashboardServiceImpl implements DashboardService {

    private final RendezVousRepository rendezVousRepository;
    private final ConsultationRepository consultationRepository;

    public DashboardServiceImpl(
            RendezVousRepository rendezVousRepository,
            ConsultationRepository consultationRepository) {
        this.rendezVousRepository = java.util.Objects.requireNonNull(rendezVousRepository);
        this.consultationRepository = java.util.Objects.requireNonNull(consultationRepository);
    }

    @Override
    public long getNombreRendezVous(LocalDate dateDebut, LocalDate dateFin) {
        Session.getInstance().exiger(Droit.CONSULTER_TABLEAU_BORD);
        return rendezVousRepository.compterRendezVous(dateDebut, dateFin);
    }

    @Override
    public long getNombrePatientsRecus(LocalDate dateDebut, LocalDate dateFin) {
        Session.getInstance().exiger(Droit.CONSULTER_TABLEAU_BORD);
        return rendezVousRepository.compterPatientsRecus(dateDebut, dateFin);
    }

    @Override
    public long getNombreConsultations(LocalDate dateDebut, LocalDate dateFin) {
        Session.getInstance().exiger(Droit.CONSULTER_TABLEAU_BORD);
        return consultationRepository.compterConsultations(dateDebut, dateFin);
    }
    @Override
    public long getNombreRendezVousDuJour() {
        Session.getInstance().exiger(Droit.CONSULTER_TABLEAU_BORD);
        return rendezVousRepository.compterRendezVousDuJour(LocalDate.now());
    }
}
