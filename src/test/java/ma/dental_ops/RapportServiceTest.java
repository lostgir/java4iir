package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.RapportFinancierDTO;
import ma.dental_ops.dto.RapportFinancierDTO.Ligne;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.repository.api.RapportRepository;
import ma.dental_ops.service.implementation.RapportServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** SCRUM-151 : rapport financier (recettes, charges, solde), sans base de données. */
public class RapportServiceTest extends TestCase {

    private static final LocalDate DEBUT = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIN = LocalDate.of(2026, 12, 31);

    private List<Ligne> recettes = List.of();
    private List<Ligne> charges = List.of();
    private RapportServiceImpl service;

    @Override
    protected void setUp() {
        service = new RapportServiceImpl(new RapportRepository() {
            @Override public List<Ligne> findRecettes(LocalDate debut, LocalDate fin) { return recettes; }
            @Override public List<Ligne> findCharges(LocalDate debut, LocalDate fin) { return charges; }
        });
        connecter(StatutUtilisateur.MEDECIN);
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    public void testTotauxEtSolde() {
        recettes = List.of(
                new Ligne("RECETTE", "Paiement FAC-1", LocalDate.of(2026, 12, 3), new BigDecimal("300.00")),
                new Ligne("RECETTE", "Paiement FAC-2", LocalDate.of(2026, 12, 10), new BigDecimal("550.50")));
        charges = List.of(new Ligne("CHARGE", "Loyer", LocalDate.of(2026, 12, 5), new BigDecimal("1000.00")));

        ResponseDTO<RapportFinancierDTO> reponse = service.genererRapport(DEBUT, FIN);

        assertTrue(reponse.succes());
        RapportFinancierDTO r = reponse.data();
        assertEquals(new BigDecimal("850.50"), r.getTotalRecettes());
        assertEquals(new BigDecimal("1000.00"), r.getTotalCharges());
        assertEquals(new BigDecimal("-149.50"), r.getSolde());
        assertEquals(3, r.getLignes().size());
        // Plus récentes d'abord
        assertEquals(LocalDate.of(2026, 12, 10), r.getLignes().get(0).date());
        assertEquals("CHARGE", r.getLignes().get(1).type());
    }

    public void testPeriodeVide() {
        RapportFinancierDTO r = service.genererRapport(DEBUT, FIN).data();
        assertEquals(new BigDecimal("0.00"), r.getSolde());
        assertTrue(r.getLignes().isEmpty());
    }

    public void testDatesInvalides() {
        assertFalse(service.genererRapport(FIN, DEBUT).succes());
        assertFalse(service.genererRapport(null, FIN).succes());
        assertFalse(service.genererRapport(DEBUT.minusYears(2), FIN).succes());
    }

    public void testSecretaireRefusee() {
        connecter(StatutUtilisateur.SECRETAIRE);
        ResponseDTO<RapportFinancierDTO> reponse = service.genererRapport(DEBUT, FIN);
        assertFalse(reponse.succes());
        assertEquals(Session.MESSAGE_DROIT_REFUSE, reponse.message());
    }

    private static void connecter(StatutUtilisateur role) {
        Session.getInstance().connecter(Utilisateur.builder().idUtilisateur(1L).statutUtilisateur(role).build());
    }
}
