package ma.dental_ops.service;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Acte;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.repository.api.ActeRepository;
import ma.dental_ops.service.implementation.ActeServiceImpl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** US-09 / SCRUM-150 : règles de validation et droits du service des actes. Aucun accès MySQL. */
public class ActeServiceTest extends TestCase {

    private FakeActeRepository repository;
    private ActeServiceImpl service;

    @Override
    protected void setUp() {
        repository = new FakeActeRepository();
        service = new ActeServiceImpl(repository);
        connecter(StatutUtilisateur.MEDECIN);
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    public void testAjoutActeValideEnregistre() {
        Acte enregistre = service.ajouterActe(acte("Détartrage", "300.00", 30));

        assertNotNull(enregistre.getId());
        assertEquals(1, repository.findAll().size());
    }

    public void testAjoutSansLibelleRefuse() {
        assertInvalide(() -> service.ajouterActe(acte("  ", "300.00", 30)), "Libellé obligatoire");
        assertTrue(repository.findAll().isEmpty());
    }

    public void testAjoutActeNullRefuse() {
        assertInvalide(() -> service.ajouterActe(null), "Acte obligatoire");
    }

    public void testPrixNegatifOuAbsentRefuse() {
        assertInvalide(() -> service.ajouterActe(acte("Soin", "-1", 30)), "Prix invalide");
        assertInvalide(() -> service.ajouterActe(acte("Soin", null, 30)), "Prix invalide");
    }

    public void testPrixZeroAccepte() {
        assertNotNull(service.ajouterActe(acte("Contrôle gratuit", "0", 15)).getId());
    }

    public void testDureeNulleOuNegativeRefusee() {
        assertInvalide(() -> service.ajouterActe(acte("Soin", "100", 0)), "Durée invalide");
        assertInvalide(() -> service.ajouterActe(acte("Soin", "100", -5)), "Durée invalide");
    }

    public void testDureeFacultative() {
        assertNotNull(service.ajouterActe(acte("Conseil", "50", null)).getId());
    }

    public void testModificationSansIdRefusee() {
        assertInvalide(() -> service.modifierActe(acte("Soin", "100", 20)), "ID obligatoire");
    }

    public void testModificationValideeAvantEnregistrement() {
        Acte acte = service.ajouterActe(acte("Soin", "100", 20));
        acte.setLibelle("");

        assertInvalide(() -> service.modifierActe(acte), "Libellé obligatoire");
        assertEquals("Soin", repository.findById(acte.getId()).getLibelle());
    }

    public void testRechercheActeIntrouvable() {
        try {
            service.rechercherActe(99L);
            fail("Un acte introuvable doit lever une erreur.");
        } catch (RuntimeException attendu) {
            assertEquals("Acte introuvable", attendu.getMessage());
        }
    }

    public void testSuppressionSansIdRefusee() {
        assertInvalide(() -> service.supprimerActe(null), "ID obligatoire");
    }

    public void testSecretaireNeGerePasLesActes() {
        connecter(StatutUtilisateur.SECRETAIRE);

        assertRefuse(() -> service.ajouterActe(acte("Soin", "100", 20)));
        assertRefuse(() -> service.afficherTousLesActes());
        assertRefuse(() -> service.supprimerActe(1L));
        assertTrue(repository.findAll().isEmpty());
    }

    public void testSansSessionAucuneAction() {
        Session.getInstance().deconnecter();

        assertRefuse(() -> service.afficherTousLesActes());
    }

    // ----- règle : acte inactif refusé -----

    public void testNouvelActeActifParDefaut() {
        Acte acte = acte("Soin", "100", 20);
        acte.setActif(null);

        assertTrue(service.ajouterActe(acte).getActif());
    }

    public void testActeActifUtilisable() {
        Acte acte = service.ajouterActe(acte("Soin", "100", 20));

        assertEquals(acte.getId(), service.exigerActeActif(acte.getId()).getId());
    }

    public void testActeInactifRefuse() {
        Acte acte = acte("Ancien soin", "100", 20);
        acte.setActif(false);
        Long id = service.ajouterActe(acte).getId();

        try {
            service.exigerActeActif(id);
            fail("Un acte inactif doit être refusé.");
        } catch (IllegalStateException attendu) {
            assertEquals(ActeServiceImpl.MESSAGE_ACTE_INACTIF, attendu.getMessage());
        }
    }

    public void testActeDesactiveDevientRefuse() {
        Acte acte = service.ajouterActe(acte("Soin", "100", 20));
        acte.setActif(false);
        service.modifierActe(acte);

        try {
            service.exigerActeActif(acte.getId());
            fail("Un acte désactivé doit être refusé.");
        } catch (IllegalStateException attendu) {
            assertEquals(ActeServiceImpl.MESSAGE_ACTE_INACTIF, attendu.getMessage());
        }
    }

    public void testActesInactifsAbsentsDeLaListeProposee() {
        service.ajouterActe(acte("Actif", "100", 20));
        Acte inactif = acte("Inactif", "100", 20);
        inactif.setActif(false);
        service.ajouterActe(inactif);

        List<Acte> proposes = service.afficherActesActifs();

        assertEquals(1, proposes.size());
        assertEquals("Actif", proposes.get(0).getLibelle());
        assertEquals(2, service.afficherTousLesActes().size());
    }

    public void testActeIntrouvableOuSansIdPourUtilisation() {
        assertInvalide(() -> service.exigerActeActif(null), "ID obligatoire");
        assertInvalide(() -> service.exigerActeActif(99L), "Acte introuvable");
    }

    // ----- outils -----

    private static Acte acte(String libelle, String prix, Integer duree) {
        return Acte.builder()
                .libelle(libelle)
                .prix(prix == null ? null : new BigDecimal(prix))
                .dureeMinutes(duree)
                .build();
    }

    static void connecter(StatutUtilisateur role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setStatutUtilisateur(role);
        Session.getInstance().connecter(utilisateur);
    }

    static void assertInvalide(Runnable action, String messageAttendu) {
        try {
            action.run();
            fail("IllegalArgumentException attendue : " + messageAttendu);
        } catch (IllegalArgumentException attendu) {
            assertEquals(messageAttendu, attendu.getMessage());
        }
    }

    static void assertRefuse(Runnable action) {
        try {
            action.run();
            fail("Accès refusé attendu");
        } catch (AccesRefuseException attendu) {
            assertNotNull(attendu.getMessage());
        }
    }

    private static class FakeActeRepository implements ActeRepository {
        private final Map<Long, Acte> actes = new LinkedHashMap<>();
        private long prochainId = 1;

        @Override
        public Acte save(Acte acte) {
            acte.setId(prochainId++);
            actes.put(acte.getId(), copie(acte));
            return acte;
        }

        @Override
        public Acte findById(Long id) {
            Acte acte = actes.get(id);
            return acte == null ? null : copie(acte);
        }

        @Override
        public List<Acte> findAll() {
            return new ArrayList<>(actes.values());
        }

        @Override
        public Acte update(Acte acte) {
            actes.put(acte.getId(), copie(acte));
            return acte;
        }

        @Override
        public void deleteById(Long id) {
            actes.remove(id);
        }

        private static Acte copie(Acte a) {
            return Acte.builder().id(a.getId()).libelle(a.getLibelle()).description(a.getDescription())
                    .prix(a.getPrix()).dureeMinutes(a.getDureeMinutes()).actif(a.getActif()).build();
        }
    }
}
