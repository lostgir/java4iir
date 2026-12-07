
package ma.dental_ops.ui.controller;

import ma.dental_ops.domain.Acte;
import ma.dental_ops.service.api.ActeService;

import java.util.List;

public class ActeController {

    private final ActeService service;

    public ActeController(ActeService service) {
        this.service = service;
    }

    public List<Acte> afficherActes() {
        return service.afficherTousLesActes();
    }

    public void ajouterActe(Acte acte) {
        service.ajouterActe(acte);
    }

    public void modifierActe(Acte acte) {
        service.modifierActe(acte);
    }

    public List<Acte> afficherActesActifs() {
        return service.afficherActesActifs();
    }

    public void supprimerActe(Long id) {
        service.supprimerActe(id);
    }
}
