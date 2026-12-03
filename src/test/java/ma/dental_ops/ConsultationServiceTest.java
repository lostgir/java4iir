package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.repository.api.ConsultationRepository;
import ma.dental_ops.service.implementation.ConsultationServiceImpl;
import java.lang.reflect.Proxy;
import java.util.List;

public class ConsultationServiceTest extends TestCase {
    @Override protected void tearDown() { Session.getInstance().deconnecter(); }

    public void testSecretaireRefuseeAvantToutAccesAuxObservations() {
        Session.getInstance().connecter(Utilisateur.builder()
                .statutUtilisateur(StatutUtilisateur.SECRETAIRE).build());
        ConsultationServiceImpl service = service((method, args) -> {
            fail("Le repository ne doit jamais être appelé pour une secrétaire.");
            return null;
        });
        refuser(() -> service.lister(1L));
        refuser(() -> service.consulter(1L, 2L));
        refuser(() -> service.enregistrerObservation(1L, 2L, "confidentiel"));
        refuser(() -> service.creer(1L, 3L));
        refuser(() -> service.cloturer(1L, 2L));
    }

    public void testSessionFermeeRefusee() {
        Session.getInstance().deconnecter();
        refuser(() -> service((m, a) -> null).lister(1L));
    }

    public void testMedecinTransmetLeDossierEtLaConsultationExacte() {
        medecin();
        ConsultationServiceImpl service = service((method, args) -> {
            assertEquals("enregistrerObservation", method);
            assertEquals(4L, args[0]);
            assertEquals(12L, args[1]);
            assertEquals("Observation clinique", args[2]);
            return true;
        });
        service.enregistrerObservation(4L, 12L, "Observation clinique");
    }

    public void testRefusDeModificationEtClotureSiRepositoryRefuse() {
        medecin();
        ConsultationServiceImpl service = service((method, args) -> false);
        try {
            service.enregistrerObservation(4L, 12L, "texte");
            fail();
        } catch (IllegalStateException expected) { assertTrue(expected.getMessage().contains("VALIDEE")); }
        try {
            service.cloturer(4L, 12L);
            fail();
        } catch (IllegalStateException expected) { assertTrue(expected.getMessage().contains("VALIDEE")); }
    }

    public void testMedecinPeutLister() {
        medecin();
        assertTrue(service((m, a) -> List.of()).lister(1L).isEmpty());
    }

    private void medecin() {
        Session.getInstance().connecter(Utilisateur.builder()
                .statutUtilisateur(StatutUtilisateur.MEDECIN).build());
    }

    private void refuser(Runnable action) {
        try { action.run(); fail("Accès clinique autorisé à tort."); }
        catch (AccesRefuseException expected) { }
    }

    private interface Reponse { Object executer(String methode, Object[] args); }

    private ConsultationServiceImpl service(Reponse reponse) {
        ConsultationRepository repository = (ConsultationRepository) Proxy.newProxyInstance(
                ConsultationRepository.class.getClassLoader(), new Class<?>[]{ConsultationRepository.class},
                (proxy, method, args) -> reponse.executer(method.getName(), args));
        return new ConsultationServiceImpl(repository);
    }
}
