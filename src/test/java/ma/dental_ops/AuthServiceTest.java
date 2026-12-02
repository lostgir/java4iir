package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.service.api.PasswordEncoder;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.AuthenticationException;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.repository.api.UtilisateurRepository;
import ma.dental_ops.service.implementation.AuthServiceImpl;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;
import java.util.Objects;

public class AuthServiceTest extends TestCase {

    private Utilisateur creerUtilisateur(boolean actif) {
        return Utilisateur.builder()
                .idUtilisateur(5L)
                .nomUtilisateur("Test")
                .prenomUtilisateur("User")
                .login("test")
                .email("test@example.com")
                .telephone("0600000000")
                .motDePasse(BCrypt.hashpw("pass123", BCrypt.gensalt()))
                .statutUtilisateur(StatutUtilisateur.SECRETAIRE)
                .actif(actif)
                .build();
    }

    public void testConnexionParLogin() {
        Utilisateur user = creerUtilisateur(true);
        AuthServiceImpl service =
                new AuthServiceImpl(new FakeRepository(user));

        Utilisateur resultat = service.login("test", "pass123");

        assertNotNull(resultat);
        assertEquals(Long.valueOf(5L), resultat.getIdUtilisateur());
        assertEquals("test", resultat.getLogin());
        assertEquals("test@example.com", resultat.getEmail());
        assertEquals(
                StatutUtilisateur.SECRETAIRE,
                resultat.getStatutUtilisateur()
        );
    }

    public void testRefusMotDePasseIncorrect() {
        AuthServiceImpl service =
                new AuthServiceImpl(new FakeRepository(creerUtilisateur(true)));

        try {
            service.login("test", "incorrect");
            fail("une AuthenticationException etait attendue");
        } catch (AuthenticationException expected) {
            // CA-01 : message generique, ne revele pas quel champ est en cause.
        }
    }

    public void testRefusLoginInconnu() {
        AuthServiceImpl service =
                new AuthServiceImpl(new FakeRepository(creerUtilisateur(true)));

        try {
            service.login("inconnu", "pass123");
            fail("une AuthenticationException etait attendue");
        } catch (AuthenticationException expected) {
            // attendu
        }
    }

    public void testRefusCompteInactif() {
        AuthServiceImpl service =
                new AuthServiceImpl(new FakeRepository(creerUtilisateur(false)));

        try {
            service.login("test", "pass123");
            fail("une AuthenticationException etait attendue");
        } catch (AuthenticationException expected) {
            // CA-01 : un compte inactif est refuse malgre un mot de passe correct.
        }
    }

    private static class FakeRepositoryBase
            implements UtilisateurRepository {
        @Override public Utilisateur save(Utilisateur u, java.sql.Connection c) { return save(u); }
        @Override public void update(Utilisateur u, java.sql.Connection c) { }
        @Override public void updateActif(Long id, boolean actif) { }
        @Override public void updateMotDePasse(Long id, String hash) { }
        @Override public long countMedecinsActifs() { return 1; }
        @Override public void creerProfilMedecin(Long id, String s, String n, java.sql.Connection c) { }
        @Override public void creerProfilSecretaire(Long id, String t, java.sql.Connection c) { }


        private final Utilisateur user;

        private FakeRepositoryBase(Utilisateur user) {
            this.user = user;
        }

        @Override
        public List<Utilisateur> findAllUtilisateurs() {
            return List.of(user);
        }

        @Override
        public Utilisateur findUtilisateurById(Long id) {
            return Objects.equals(user.getIdUtilisateur(), id) ? user : null;
        }

        @Override
        public Utilisateur findByLogin(String login) {
            return Objects.equals(user.getLogin(), login) ? user : null;
        }

        @Override
        public Utilisateur findByEmail(String email) {
            return Objects.equals(user.getEmail(), email) ? user : null;
        }

        @Override
        public Utilisateur save(Utilisateur value) {
            return value;
        }

        @Override
        public void updateProfile(
                Long id, String nom, String prenom, String telephone) {
            user.setNomUtilisateur(nom);
            user.setPrenomUtilisateur(prenom);
            user.setTelephone(telephone);
        }
    }

    public void testConnexionParAdresseEmail() {
        AuthServiceImpl service =
                new AuthServiceImpl(new FakeRepository(creerUtilisateur(true)));

        Utilisateur resultat = service.login("  test@example.com ", "pass123");

        assertEquals("test", resultat.getLogin());
    }

    public void testChampsVidesRefusesSansInterrogerLaBase() {
        CountingRepository repository = new CountingRepository(creerUtilisateur(true));
        AuthServiceImpl service = new AuthServiceImpl(repository);

        String[][] saisies = {{"", "pass123"}, {"test", ""}, {null, null}, {"   ", "pass123"}};
        for (String[] saisie : saisies) {
            try {
                service.login(saisie[0], saisie[1]);
                fail("une AuthenticationException etait attendue");
            } catch (AuthenticationException expected) {
                // CA-01 : meme message generique que pour un mauvais mot de passe.
                assertEquals("Identifiant ou mot de passe incorrect.", expected.getMessage());
            }
        }
        assertEquals(0, repository.appels);
    }

    public void testUtiliseLePasswordEncoderInjecte() {
        Utilisateur user = creerUtilisateur(true);
        user.setMotDePasse("hash-factice");
        PasswordEncoder encoderFactice = new PasswordEncoder() {
            @Override public String encode(String clair) { return "hash-factice"; }
            @Override public boolean matches(String clair, String hash) {
                return "secret".equals(clair) && "hash-factice".equals(hash);
            }
        };
        AuthServiceImpl service = new AuthServiceImpl(new FakeRepository(user), encoderFactice);

        assertNotNull(service.login("test", "secret"));
    }

    private static final class CountingRepository extends FakeRepositoryBase {
        private int appels;

        private CountingRepository(Utilisateur user) {
            super(user);
        }

        @Override
        public Utilisateur findByLogin(String login) {
            appels++;
            return super.findByLogin(login);
        }

        @Override
        public Utilisateur findByEmail(String email) {
            appels++;
            return super.findByEmail(email);
        }
    }

    private static final class FakeRepository extends FakeRepositoryBase {
        private FakeRepository(Utilisateur user) {
            super(user);
        }
    }
}
