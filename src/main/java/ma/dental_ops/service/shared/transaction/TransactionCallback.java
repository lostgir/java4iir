package ma.dental_ops.service.shared.transaction;

import java.sql.Connection;

/**
 * Traitement exécuté dans une transaction. Tous les repositories appelés
 * doivent utiliser la connexion reçue, pour faire partie de la même transaction.
 */
@FunctionalInterface
public interface TransactionCallback<T> {

    T execute(Connection connection) throws Exception;
}
