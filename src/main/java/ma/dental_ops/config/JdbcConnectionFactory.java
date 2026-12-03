package ma.dental_ops.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fabrique JDBC unique de l'application.
 *
 * <p>La fabrique est un singleton, mais chaque appel a
 * {@link #createConnection()} retourne une nouvelle connexion que l'appelant
 * doit fermer.</p>
 */
public final class JdbcConnectionFactory {

    private static final JdbcConnectionFactory INSTANCE = new JdbcConnectionFactory();

    private final String url;
    private final String user;
    private final String password;

    private JdbcConnectionFactory() {
        // Configuration externe (à côté du JAR), voir AppConfig.
        Properties properties = AppConfig.load();
        // Puis récuperer le driver , url , user , et password
        String driver = requiredProperty(properties, "dataSource.driver");
        url = requiredProperty(properties, "dataSource.url");
        user = requiredProperty(properties, "dataSource.user");
        password = propertyAllowingEmptyValue(properties, "dataSource.pass");

        // try catch pour verifier l'existance du driver jdbc
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote JDBC introuvable : " + driver, e);
        }
    }

    public static JdbcConnectionFactory getInstance() {
        return INSTANCE;
    }
    // Contact avec my sql pour la connection
    public Connection createConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private static String requiredProperty(Properties properties, String key) {
        String value = AppConfig.get(properties, key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Propriete obligatoire absente : " + key
                    + " (fichier : " + AppConfig.source() + ")");
        }
        return value.trim();
    }

    private static String propertyAllowingEmptyValue(Properties properties, String key) {
        String value = AppConfig.get(properties, key);
        if (value == null) {
            throw new IllegalStateException("Propriete obligatoire absente : " + key
                    + " (fichier : " + AppConfig.source() + ")");
        }
        return value.trim();
    }
}
