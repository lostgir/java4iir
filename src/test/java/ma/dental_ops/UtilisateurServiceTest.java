package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.repository.api.UtilisateurRepository;
import ma.dental_ops.service.implementation.UtilisateurServiceImpl;

import java.util.List;
import java.util.Objects;

public class UtilisateurServiceTest extends TestCase {

    public void testProfileUpdatePersistsCoordinatesAndLeavesLoginAndRoleUntouched() {
        Utilisateur stored = Utilisateur.builder()
                .idUtilisateur(9L)
                .nomUtilisateur("Avant")
                .prenomUtilisateur("Test")
                .login("test")
                .email("identifiant@example.com")
                .telephone("0600000000")
                .motDePasse("hash")
                .statutUtilisateur(StatutUtilisateur.SECRETAIRE)
                .actif(true)
                .build();

        FakeRepository repository = new FakeRepository(stored);
        UtilisateurServiceImpl service =
                new UtilisateurServiceImpl(repository);

        Utilisateur updated = service.updateProfile(
                9L,
                "  Nouveau ",
                " Prénom ",
                " 0612345678 "
        );

        assertEquals("Nouveau", updated.getNomUtilisateur());
        assertEquals("Prénom", updated.getPrenomUtilisateur());
        assertEquals("0612345678", updated.getTelephone());
        assertEquals("test", updated.getLogin());
        assertEquals("identifiant@example.com", updated.getEmail());
        assertEquals(
                StatutUtilisateur.SECRETAIRE,
                updated.getStatutUtilisateur()
        );
        assertEquals("hash", updated.getMotDePasse());
        assertTrue(updated.isActif());
        assertEquals(9L, repository.lastUpdatedId);
    }

    public void testRequiredNamesCannotBeBlank() {
        FakeRepository repository = new FakeRepository(
                Utilisateur.builder().idUtilisateur(1L).build()
        );
        UtilisateurServiceImpl service =
                new UtilisateurServiceImpl(repository);

        try {
            service.updateProfile(1L, " ", "Nom", "0600000000");
            fail("Un nom vide doit être refusé.");
        } catch (IllegalArgumentException expected) {
            assertEquals(-1L, repository.lastUpdatedId);
        }
    }

    public void testFindByLoginEtParEmail() {
        Utilisateur stored = Utilisateur.builder().idUtilisateur(3L).login("secretaire")
                .email("secretaire@dentalsoft.ma").build();
        UtilisateurServiceImpl service = new UtilisateurServiceImpl(new FakeRepository(stored));

        assertSame(stored, service.findByLogin(" secretaire "));
        assertNull(service.findByLogin("inconnu"));
        assertNull(service.findByLogin("  "));
        assertSame(stored, service.findByLoginOrEmail("secretaire@dentalsoft.ma"));
    }

    private static final class FakeRepository
            implements UtilisateurRepository {
        @Override public Utilisateur save(Utilisateur u, java.sql.Connection c) { return save(u); }
        @Override public void update(Utilisateur u, java.sql.Connection c) { }
        @Override public void updateActif(Long id, boolean actif) { }
        @Override public void updateMotDePasse(Long id, String hash) { }
        @Override public long countMedecinsActifs() { return 1; }
        @Override public void creerProfilMedecin(Long id, String s, String n, java.sql.Connection c) { }
        @Override public void creerProfilSecretaire(Long id, String t, java.sql.Connection c) { }


        private final Utilisateur stored;
        private long lastUpdatedId = -1L;

        private FakeRepository(Utilisateur stored) {
            this.stored = stored;
        }

        @Override
        public List<Utilisateur> findAllUtilisateurs() {
            return List.of(stored);
        }

        @Override
        public Utilisateur findUtilisateurById(Long id) {
            return Objects.equals(stored.getIdUtilisateur(), id)
                    ? stored : null;
        }

        @Override
        public Utilisateur findByLogin(String login) {
            return Objects.equals(stored.getLogin(), login)
                    ? stored : null;
        }

        @Override
        public Utilisateur findByEmail(String email) {
            return Objects.equals(stored.getEmail(), email)
                    ? stored : null;
        }

        @Override
        public Utilisateur save(Utilisateur utilisateur) {
            return utilisateur;
        }

        @Override
        public void updateProfile(
                Long id, String nom, String prenom, String telephone) {
            lastUpdatedId = id;
            stored.setNomUtilisateur(nom);
            stored.setPrenomUtilisateur(prenom);
            stored.setTelephone(telephone);
        }
    }
}