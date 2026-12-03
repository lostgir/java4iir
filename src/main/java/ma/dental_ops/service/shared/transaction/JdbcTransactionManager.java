package ma.dental_ops.service.shared.transaction;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.service.shared.exception.ServiceException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

/**
 * Implémentation JDBC du service de transaction.
 *
 * <ol>
 *   <li>ouvre une connexion et désactive l'auto-commit ;</li>
 *   <li>exécute le traitement avec cette connexion ;</li>
 *   <li>commit si tout réussit, rollback sinon ;</li>
 *   <li>remet l'auto-commit et ferme la connexion dans tous les cas.</li>
 * </ol>
 * Une erreur métier (RuntimeException) est relancée telle quelle après le
 * rollback ; une erreur technique (SQLException...) devient une ServiceException.
 */
public class JdbcTransactionManager implements TransactionManager {

    private final ConnectionProvider connectionProvider;

    /** Constructeur utilisé par l'ApplicationContext. */
    public JdbcTransactionManager(JdbcConnectionFactory connectionFactory) {
        this(Objects.requireNonNull(connectionFactory, "connectionFactory")::createConnection);
    }

    public JdbcTransactionManager(ConnectionProvider connectionProvider) {
        this.connectionProvider = Objects.requireNonNull(connectionProvider, "connectionProvider");
    }

    @Override
    public <T> T executeInTransaction(TransactionCallback<T> callback) {
        Objects.requireNonNull(callback, "Le traitement transactionnel est obligatoire");

        Connection connection;
        try {
            connection = connectionProvider.getConnection();
        } catch (SQLException e) {
            throw new ServiceException("Connexion à la base de données impossible", e);
        }

        try (connection) {
            boolean autoCommitInitial = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T resultat = callback.execute(connection);
                connection.commit();
                return resultat;
            } catch (Exception erreur) {
                annuler(connection, erreur);
                if (erreur instanceof RuntimeException runtime) {
                    throw runtime;
                }
                throw new ServiceException("Échec de la transaction : aucune modification n'a été enregistrée", erreur);
            } finally {
                restaurerAutoCommit(connection, autoCommitInitial);
            }
        } catch (SQLException e) {
            // commit, getAutoCommit ou fermeture impossible
            throw new ServiceException("Erreur lors de la transaction JDBC", e);
        }
    }

    private static void annuler(Connection connection, Exception erreurOriginale) {
        try {
            connection.rollback();
        } catch (SQLException erreurRollback) {
            erreurOriginale.addSuppressed(erreurRollback);
        }
    }

    private static void restaurerAutoCommit(Connection connection, boolean autoCommitInitial) {
        try {
            connection.setAutoCommit(autoCommitInitial);
        } catch (SQLException ignoree) {
            // La connexion est fermée juste après : rien d'autre à faire.
        }
    }
}
