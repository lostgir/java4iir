
package ma.dental_ops.service.implementation;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.enums.Droit;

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

    @Override
    public Ordonnance creerOrdonnance(
            Ordonnance ordonnance,
            List<OrdonnanceMedicament> medicaments) {
        Session.getInstance().exiger(Droit.GERER_DOCUMENTS_MEDICAUX);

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

        Ordonnance saved = ordonnanceRepository.save(ordonnance);

        for (OrdonnanceMedicament ligne : medicaments) {
            ligne.setOrdonnanceId(saved.getId());
            ligneRepository.save(ligne);
        }

        return saved;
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
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        ligneRepository.deleteByOrdonnanceId(id);
        ordonnanceRepository.deleteById(id);
    }
}
