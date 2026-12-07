
package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Allergie;
import ma.dental_ops.repository.api.AllergieRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AllergieRepositoryImplt implements AllergieRepository {

    @Override
    public List<Allergie> findByPatientId(Long patientId) {

        String sql = """
                SELECT a.id_allergie, a.nom, a.description,
                       pa.severite, pa.observations
                FROM allergie a
                INNER JOIN patient_allergie pa
                    ON a.id_allergie = pa.allergie_id
                WHERE pa.patient_id = ?
                """;

        List<Allergie> allergies = new ArrayList<>();

        try (Connection connection =
                     JdbcConnectionFactory.getInstance().createConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, patientId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    Allergie allergie = new Allergie();

                    allergie.setIdAllergie(
                            rs.getLong("id_allergie")
                    );

                    allergie.setNom(rs.getString("nom"));

                    allergie.setDescription(
                            rs.getString("description")
                    );

                    allergie.setSeverite(
                            rs.getString("severite")
                    );

                    allergie.setObservations(
                            rs.getString("observations")
                    );

                    allergies.add(allergie);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la récupération des allergies", e
            );
        }

        return allergies;
    }

    @Override
    public void addAllergieToPatient(
            Long patientId,
            Long allergieId,
            String severite,
            String observations) {

        String sql = """
                INSERT INTO patient_allergie
                (patient_id, allergie_id, severite, observations)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection =
                     JdbcConnectionFactory.getInstance().createConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, patientId);
            statement.setLong(2, allergieId);
            statement.setString(3, severite);
            statement.setString(4, observations);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'ajout de l'allergie au patient", e
            );
        }
    }

    @Override
    public void removeAllergieFromPatient(
            Long patientId,
            Long allergieId) {

        String sql = """
                DELETE FROM patient_allergie
                WHERE patient_id = ? AND allergie_id = ?
                """;

        try (Connection connection =
                     JdbcConnectionFactory.getInstance().createConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, patientId);
            statement.setLong(2, allergieId);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la suppression de l'allergie", e
            );
        }
    }
}
