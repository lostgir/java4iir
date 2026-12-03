
package ma.dental_ops.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class DataSource {

    private static DataSource instance;

    private String url;
    private String user;
    private String pass;

    private DataSource() {
        Properties properties = new Properties();

        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                throw new RuntimeException(
                        "Fichier application.properties introuvable");
            }

            properties.load(input);

            url = properties.getProperty("DataSource.url");
            user = properties.getProperty("DataSource.user");
            pass = properties.getProperty("DataSource.pass");

            if (url == null || user == null || pass == null) {
                throw new RuntimeException(
                        "Configuration MySQL incomplète");
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erreur de lecture de la configuration", e);
        }
    }

    public static synchronized DataSource getInstance() {
        if (instance == null) {
            instance = new DataSource();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            System.out.println("\n========== TEST CONNEXION ==========");
            System.out.println("URL utilisée : " + url);

            Connection connection =
                    DriverManager.getConnection(url, user, pass);

            System.out.println("Connexion MySQL réussie !");

            // Informations sur la connexion
            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT DATABASE(), @@hostname, @@port")) {

                if (rs.next()) {
                    System.out.println("Base utilisée : " + rs.getString(1));
                    System.out.println("Serveur : " + rs.getString(2));
                    System.out.println("Port MySQL interne : " + rs.getString(3));
                }
            }

            System.out.println("\n--- Vérification des tables ---");

            String sql =
                    "SELECT TABLE_SCHEMA, TABLE_NAME " +
                            "FROM information_schema.TABLES " +
                            "WHERE TABLE_NAME IN " +
                            "('antecedent', 'dossier_antecedent', 'dossier_medical')";

            try (Statement stmt = connection.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                boolean trouve = false;

                while (rs.next()) {
                    trouve = true;

                    System.out.println(
                            "Table trouvée : "
                                    + rs.getString("TABLE_SCHEMA")
                                    + "."
                                    + rs.getString("TABLE_NAME")
                    );
                }

                if (!trouve) {
                    System.out.println("AUCUNE TABLE TROUVÉE !");
                }
            }

            System.out.println("====================================\n");

            return connection;

        } catch (SQLException e) {
            e.printStackTrace();

            throw new RuntimeException(
                    "Impossible de se connecter à MySQL", e);
        }
    }
}
