package ma.dental_ops.service.shared.transaction;

import junit.framework.TestCase;
import ma.dental_ops.service.shared.exception.ServiceException;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransactionManagerTest extends TestCase {

    /** Fausse connexion qui note les appels de transaction. */
    private final List<String> appels = new ArrayList<>();
    private boolean autoCommit = true;

    private Connection fausseConnexion() {
        return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getAutoCommit":
                            return autoCommit;
                        case "setAutoCommit":
                            autoCommit = (Boolean) args[0];
                            appels.add("autoCommit=" + autoCommit);
                            return null;
                        case "commit":
                        case "rollback":
                        case "close":
                            appels.add(method.getName());
                            return null;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    public void testCommitSiToutReussit() {
        JdbcTransactionManager manager = new JdbcTransactionManager(this::fausseConnexion);

        String resultat = manager.executeInTransaction(connection -> "patient 12");

        assertEquals("patient 12", resultat);
        assertEquals(List.of("autoCommit=false", "commit", "autoCommit=true", "close"), appels);
    }

    public void testRollbackEtErreurMetierRelanceeTelleQuelle() {
        JdbcTransactionManager manager = new JdbcTransactionManager(this::fausseConnexion);
        IllegalArgumentException erreur = new IllegalArgumentException("Médecin introuvable");

        try {
            manager.executeInTransaction(connection -> {
                throw erreur;
            });
            fail("L'erreur métier doit être relancée");
        } catch (IllegalArgumentException relancee) {
            assertSame(erreur, relancee);
        }
        assertEquals(List.of("autoCommit=false", "rollback", "autoCommit=true", "close"), appels);
    }

    public void testErreurTechniqueDevientServiceException() {
        JdbcTransactionManager manager = new JdbcTransactionManager(this::fausseConnexion);

        try {
            manager.executeInTransaction(connection -> {
                throw new SQLException("Duplicate entry");
            });
            fail("Une ServiceException est attendue");
        } catch (ServiceException attendue) {
            assertTrue(attendue.getCause() instanceof SQLException);
        }
        assertTrue(appels.contains("rollback"));
        assertFalse(appels.contains("commit"));
        assertTrue(appels.contains("close"));
    }

    public void testConnexionImpossible() {
        JdbcTransactionManager manager = new JdbcTransactionManager(() -> {
            throw new SQLException("Communications link failure");
        });

        try {
            manager.executeInTransaction(connection -> "x");
            fail("Une ServiceException est attendue");
        } catch (ServiceException attendue) {
            assertEquals("Connexion à la base de données impossible", attendue.getMessage());
        }
    }
}
