
package ma.dental_ops.service.implementation;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.enums.Droit;

import ma.dental_ops.domain.Acte;
import ma.dental_ops.repository.api.ActeRepository;
import ma.dental_ops.service.api.ActeService;

import java.util.List;

public class ActeServiceImpl implements ActeService {

    private final ActeRepository acteRepository;

    public ActeServiceImpl(ActeRepository acteRepository) {
        this.acteRepository = acteRepository;
    }

    @Override
    public Acte ajouterActe(Acte acte) {
        Session.getInstance().exiger(Droit.GERER_REFERENTIELS);
        validerActe(acte);
        return acteRepository.save(acte);
    }

    @Override
    public Acte rechercherActe(Long id) {
        Session.getInstance().exiger(Droit.GERER_REFERENTIELS);
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        Acte acte = acteRepository.findById(id);

        if (acte == null) {
            throw new RuntimeException("Acte introuvable");
        }

        return acte;
    }

    @Override
    public List<Acte> afficherTousLesActes() {
        Session.getInstance().exiger(Droit.GERER_REFERENTIELS);
        return acteRepository.findAll();
    }

    @Override
    public Acte modifierActe(Acte acte) {
        Session.getInstance().exiger(Droit.GERER_REFERENTIELS);
        validerActe(acte);

        if (acte.getId() == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        return acteRepository.update(acte);
    }

    @Override
    public void supprimerActe(Long id) {
        Session.getInstance().exiger(Droit.GERER_REFERENTIELS);
        if (id == null) {
            throw new IllegalArgumentException("ID obligatoire");
        }

        acteRepository.deleteById(id);
    }

    private void validerActe(Acte acte) {
        if (acte == null) {
            throw new IllegalArgumentException("Acte obligatoire");
        }

        if (acte.getLibelle() == null || acte.getLibelle().isBlank()) {
            throw new IllegalArgumentException("Libellé obligatoire");
        }

        if (acte.getPrix() == null || acte.getPrix().signum() < 0) {
            throw new IllegalArgumentException("Prix invalide");
        }

        if (acte.getDureeMinutes() != null
                && acte.getDureeMinutes() <= 0) {
            throw new IllegalArgumentException("Durée invalide");
        }
    }
}
