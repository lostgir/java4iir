
package ma.dental_ops.service.implementation;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.enums.StatutOrdonnance;

import ma.dental_ops.domain.Ordonnance;
import ma.dental_ops.domain.OrdonnanceMedicament;
import ma.dental_ops.repository.api.OrdonnanceRepository;
import ma.dental_ops.repository.api.OrdonnanceMedicamentRepository;
import ma.dental_ops.repository.api.MedicamentRepository;
import ma.dental_ops.service.api.OrdonnanceService;

import java.util.List;

public class OrdonnanceServiceImpl implements OrdonnanceService {

    private final OrdonnanceRepository ordonnanceRepository;
    private final OrdonnanceMedicamentRepository ligneRepository;
    private final MedicamentRepository medicamentRepository;

    public OrdonnanceServiceImpl(
            OrdonnanceRepository ordonnanceRepository,
            OrdonnanceMedicamentRepository ligneRepository,
            MedicamentRepository medicamentRepository) {

        this.ordonnanceRepository = ordonnanceRepository;
        this.ligneRepository = ligneRepository;
        this.medicamentRepository = medicamentRepository;
    }

    public static final String MESSAGE_ORDONNANCE_EMISE =
            "Ordonnance émise : elle ne peut plus être modifiée.";

    @Override
    public Ordonnance creerOrdonnance(
            Ordonnance ordonnance,
            List<OrdonnanceMedicament> medicaments) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);

        valider(ordonnance, medicaments);
        ordonnance.setStatut(StatutOrdonnance.BROUILLON);

        Ordonnance saved = ordonnanceRepository.save(ordonnance);
        enregistrerLignes(saved.getId(), medicaments);

        return saved;
    }

    @Override
    public Ordonnance modifierOrdonnance(
            Ordonnance ordonnance,
            List<OrdonnanceMedicament> medicaments) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);

        if (ordonnance == null || ordonnance.getId() == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        exigerBrouillon(ordonnance.getId());
        valider(ordonnance, medicaments);
        ordonnance.setStatut(StatutOrdonnance.BROUILLON);

        Ordonnance modifiee = ordonnanceRepository.update(ordonnance);
        ligneRepository.deleteByOrdonnanceId(ordonnance.getId());
        enregistrerLignes(ordonnance.getId(), medicaments);

        return modifiee;
    }

    @Override
    public Ordonnance emettreOrdonnance(Long id) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);

        Ordonnance ordonnance = exigerBrouillon(id);
        ordonnance.setStatut(StatutOrdonnance.EMISE);

        return ordonnanceRepository.update(ordonnance);
    }

    private Ordonnance exigerBrouillon(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        Ordonnance existante = ordonnanceRepository.findById(id);

        if (existante == null) {
            throw new IllegalArgumentException("Ordonnance introuvable");
        }

        if (existante.getStatut() == StatutOrdonnance.EMISE) {
            throw new IllegalStateException(MESSAGE_ORDONNANCE_EMISE);
        }

        return existante;
    }

    private void valider(Ordonnance ordonnance, List<OrdonnanceMedicament> medicaments) {
        if (ordonnance == null || ordonnance.getConsultationId() == null) {
            throw new IllegalArgumentException("Consultation obligatoire");
        }

        if (ordonnance.getDateOrdonnance() == null) {
            throw new IllegalArgumentException("Date obligatoire");
        }

        if (medicaments == null || medicaments.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ajoutez au moins un médicament"
            );
        }

        for (OrdonnanceMedicament ligne : medicaments) {

            if (ligne.getMedicamentId() == null
                    || ligne.getQuantite() == null
                    || ligne.getQuantite() <= 0
                    || ligne.getPosologie() == null
                    || ligne.getPosologie().isBlank()) {
                throw new IllegalArgumentException(
                        "Informations du médicament invalides"
                );
            }

            if (medicamentRepository.findById(ligne.getMedicamentId()) == null) {
                throw new IllegalArgumentException("Médicament introuvable");
            }
        }
    }

    private void enregistrerLignes(Long ordonnanceId, List<OrdonnanceMedicament> medicaments) {
        for (OrdonnanceMedicament ligne : medicaments) {
            ligne.setOrdonnanceId(ordonnanceId);
            ligneRepository.save(ligne);
        }
    }

    @Override
    public List<Ordonnance> afficherOrdonnances() {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);
        return ordonnanceRepository.findAll();
    }

    @Override
    public List<OrdonnanceMedicament> afficherMedicaments(Long ordonnanceId) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);
        return ligneRepository.findByOrdonnanceId(ordonnanceId);
    }

    @Override
    public void supprimerOrdonnance(Long id) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);
        exigerBrouillon(id);

        ligneRepository.deleteByOrdonnanceId(id);
        ordonnanceRepository.deleteById(id);
    }
}
