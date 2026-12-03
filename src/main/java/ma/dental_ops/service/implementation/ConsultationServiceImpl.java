package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Consultation;
import ma.dental_ops.repository.api.ConsultationRepository;
import ma.dental_ops.service.api.ConsultationService;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ConsultationServiceImpl implements ConsultationService {
    private final ConsultationRepository repository;

    public ConsultationServiceImpl(ConsultationRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public Consultation creer(Long dossierId, Long rendezVousId) {
        autoriser(dossierId);
        verifierId(rendezVousId);
        return repository.creer(dossierId, rendezVousId, LocalDate.now());
    }

    @Override
    public Consultation consulter(Long dossierId, Long consultationId) {
        autoriser(dossierId);
        verifierId(consultationId);
        Consultation consultation = repository.trouver(dossierId, consultationId);
        if (consultation == null) throw new IllegalArgumentException("Consultation introuvable dans ce dossier.");
        return consultation;
    }

    @Override
    public List<Consultation> lister(Long dossierId) {
        autoriser(dossierId);
        return List.copyOf(repository.lister(dossierId));
    }

    @Override
    public void enregistrerObservation(Long dossierId, Long consultationId, String observation) {
        autoriser(dossierId);
        verifierId(consultationId);
        if (observation == null) throw new IllegalArgumentException("L'observation est obligatoire.");
        if (!repository.enregistrerObservation(dossierId, consultationId, observation)) {
            throw new IllegalStateException("Consultation introuvable dans ce dossier ou déjà VALIDEE.");
        }
    }

    @Override
    public void cloturer(Long dossierId, Long consultationId) {
        autoriser(dossierId);
        verifierId(consultationId);
        if (!repository.valider(dossierId, consultationId)) {
            throw new IllegalStateException("Consultation introuvable dans ce dossier ou déjà VALIDEE.");
        }
    }

    private void autoriser(Long dossierId) {
        Session.getInstance().exiger(Droit.GERER_CONSULTATIONS);
        verifierId(dossierId);
    }

    private void verifierId(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Identifiant obligatoire et strictement positif.");
    }
}
