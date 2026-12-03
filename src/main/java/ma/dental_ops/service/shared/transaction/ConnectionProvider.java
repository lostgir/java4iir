package ma.dental_ops.service.shared.transaction;

import java.sql.Connection;
import java.sql.SQLException;

/** Fournit une nouvelle connexion JDBC (en production : JdbcConnectionFactory). */
@FunctionalInterface
public interface ConnectionProvider {

    Connection getConnection() throws SQLException;
}
