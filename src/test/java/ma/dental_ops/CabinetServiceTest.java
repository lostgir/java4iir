package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Cabinet;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.repository.api.CabinetRepository;
import ma.dental_ops.service.implementation.CabinetServiceImpl;
import ma.dental_ops.service.shared.exception.ValidationException;

/** US-18 / CA-07 : paramètres du cabinet. */
public class CabinetServiceTest extends TestCase {

    private Cabinet enregistre;
    private final CabinetRepository repository = new CabinetRepository() {
        @Override public Cabinet find() { return enregistre; }
        @Override public void save(Cabinet cabinet) { enregistre = cabinet; }
    };
    private final CabinetServiceImpl service = new CabinetServiceImpl(repository);

    @Override
    protected void setUp() {
        Session.getInstance().connecter(Utilisateur.builder().idUtilisateur(1L)
                .statutUtilisateur(StatutUtilisateur.MEDECIN).actif(true).build());
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    public void testParametresVidesAvantPremiereSaisie() {
        assertEquals("", service.getParametres().nom());
    }

    public void testEnregistrerPuisRelire() {
        service.enregistrerParametres(new CabinetDto("  Cabinet Al Amal ", "Rabat", "0537000000",
                "contact@alamal.ma", ""));

        CabinetDto relu = service.getParametres();
        assertEquals("Cabinet Al Amal", relu.nom());
        assertEquals("contact@alamal.ma", relu.email());
        assertNull(relu.logoChemin());
    }

    public void testErreursParChamp() {
        try {
            service.enregistrerParametres(new CabinetDto("", null, "abc", "pas-un-email", null));
            fail("Une ValidationException était attendue");
        } catch (ValidationException attendue) {
            assertTrue(attendue.getErreurs().containsKey(CabinetServiceImpl.CHAMP_NOM));
            assertTrue(attendue.getErreurs().containsKey(CabinetServiceImpl.CHAMP_TELEPHONE));
            assertTrue(attendue.getErreurs().containsKey(CabinetServiceImpl.CHAMP_EMAIL));
            assertNull(enregistre);
        }
    }

    public void testModificationReserveeAuMedecin() {
        Session.getInstance().connecter(Utilisateur.builder().idUtilisateur(2L)
                .statutUtilisateur(StatutUtilisateur.SECRETAIRE).actif(true).build());
        try {
            service.enregistrerParametres(new CabinetDto("Cabinet", null, null, null, null));
            fail("Une secrétaire ne doit pas modifier les paramètres du cabinet");
        } catch (AccesRefuseException attendue) {
            assertNull(enregistre);
        }
    }
}
