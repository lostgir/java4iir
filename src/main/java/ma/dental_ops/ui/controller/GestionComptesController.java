package ma.dental_ops.ui.controller;

import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.dto.utilisateur.UtilisateurCreateRequest;
import ma.dental_ops.dto.utilisateur.UtilisateurDto;
import ma.dental_ops.dto.utilisateur.UtilisateurUpdateRequest;
import ma.dental_ops.service.api.GestionComptesService;

import java.util.List;
import java.util.Objects;

/**
 * US-18 : relie l'écran « Comptes et paramètres du cabinet » (E-12) au service.
 * Les erreurs (ValidationException, AccesRefuseException...) remontent à la vue,
 * qui les affiche par champ.
 */
public class GestionComptesController {

    private final GestionComptesService gestionComptesService;

    public GestionComptesController(GestionComptesService gestionComptesService) {
        this.gestionComptesService = Objects.requireNonNull(gestionComptesService);
    }

    public List<UtilisateurDto> listerComptes() {
        return gestionComptesService.listerComptes();
    }

    public UtilisateurDto creerCompte(UtilisateurCreateRequest requete) {
        return gestionComptesService.creerCompte(requete);
    }

    public UtilisateurDto modifierCompte(UtilisateurUpdateRequest requete) {
        return gestionComptesService.modifierCompte(requete);
    }

    public void changerEtat(UtilisateurDto compte) {
        if (compte.actif()) {
            gestionComptesService.desactiverCompte(compte.id());
        } else {
            gestionComptesService.activerCompte(compte.id());
        }
    }

    public void reinitialiserMotDePasse(Long utilisateurId, String motDePasse, String confirmation) {
        gestionComptesService.reinitialiserMotDePasse(utilisateurId, motDePasse, confirmation);
    }

    public CabinetDto getParametresCabinet() {
        return gestionComptesService.getParametresCabinet();
    }

    public CabinetDto enregistrerParametresCabinet(CabinetDto parametres) {
        return gestionComptesService.enregistrerParametresCabinet(parametres);
    }
}
