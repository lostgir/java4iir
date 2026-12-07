
package ma.dental_ops.ui.controller;

import ma.dental_ops.domain.*;
import ma.dental_ops.repository.api.MedicamentRepository;
import ma.dental_ops.service.api.OrdonnanceService;

import java.util.List;

public class OrdonnanceController {

    private final OrdonnanceService service;
    private final MedicamentRepository medicamentRepository;

    public OrdonnanceController(
            OrdonnanceService service,
            MedicamentRepository medicamentRepository) {
        this.service = service;
        this.medicamentRepository = medicamentRepository;
    }

    public List<Medicament> afficherMedicamentsDisponibles() {
        return medicamentRepository.findAll();
    }

    public List<Ordonnance> afficherOrdonnances() {
        return service.afficherOrdonnances();
    }

    public List<OrdonnanceMedicament> afficherMedicamentsOrdonnance(Long id) {
        return service.afficherMedicaments(id);
    }

    public void creerOrdonnance(
            Ordonnance ordonnance,
            List<OrdonnanceMedicament> medicaments) {
        service.creerOrdonnance(ordonnance, medicaments);
    }

    public void emettreOrdonnance(Long id) {
        service.emettreOrdonnance(id);
    }

    public void supprimerOrdonnance(Long id) {
        service.supprimerOrdonnance(id);
    }
}
