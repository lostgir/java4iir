package ma.dental_ops;

import ma.dental_ops.config.JdbcConnectionFactory;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnexion {

    public static void main(String[] args) {

        try (Connection connection =
                     JdbcConnectionFactory.getInstance().createConnection()) {

            System.out.println("Connexion MySQL réussie !");

            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT DATABASE(), VERSION()")) {

                if (rs.next()) {
                    System.out.println(
                            "Base : " + rs.getString(1)
                    );
                    System.out.println(
                            "Version MySQL : " + rs.getString(2)
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Échec de connexion !");
            e.printStackTrace();
        }
    }
}