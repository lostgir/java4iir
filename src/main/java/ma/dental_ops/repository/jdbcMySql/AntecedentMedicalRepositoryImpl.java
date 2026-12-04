
package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.AntecedentMedical;
import ma.dental_ops.repository.api.AntecedentMedicalRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AntecedentMedicalRepositoryImpl
        implements AntecedentMedicalRepository {

    private final JdbcConnectionFactory connectionFactory;

    public AntecedentMedicalRepositoryImpl() {
        this(JdbcConnectionFactory.getInstance());
    }

    public AntecedentMedicalRepositoryImpl(JdbcConnectionFactory connectionFactory) {
        this.connectionFactory = java.util.Objects.requireNonNull(connectionFactory);
    }

    @Override
    public AntecedentMedical save(AntecedentMedical antecedent) {

        try (Connection connection =
                     connectionFactory.createConnection()) {

            return save(antecedent, connection);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la création de l'antécédent médical", e);
        }
    }

    @Override
    public AntecedentMedical save(
            AntecedentMedical antecedent,
            Connection connection) {

        String sql = """
                INSERT INTO antecedent_medical
                (dossier_id, type_antecedent, description,
                 date_debut, observations)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, antecedent.getDossierId());
            ps.setString(2, antecedent.getTypeAntecedent());
            ps.setString(3, antecedent.getDescription());

            if (antecedent.getDateDebut() != null) {
                ps.setDate(4, Date.valueOf(antecedent.getDateDebut()));
            } else {
                ps.setNull(4, Types.DATE);
            }

            ps.setString(5, antecedent.getObservations());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    antecedent.setId(rs.getLong(1));
                }
            }

            return antecedent;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'insertion de l'antécédent médical", e);
        }
    }

    @Override
    public List<AntecedentMedical> findByDossierId(Long dossierId) {

        String sql = """
                SELECT id_antecedent, dossier_id, type_antecedent,
                       description, date_debut, observations,
                       date_enregistrement
                FROM antecedent_medical
                WHERE dossier_id = ?
                ORDER BY date_enregistrement DESC
                """;

        List<AntecedentMedical> antecedents = new ArrayList<>();

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, dossierId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    antecedents.add(mapResultSet(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche des antécédents", e);
        }

        return antecedents;
    }

    @Override
    public AntecedentMedical findById(Long id) {

        String sql = """
                SELECT id_antecedent, dossier_id, type_antecedent,
                       description, date_debut, observations,
                       date_enregistrement
                FROM antecedent_medical
                WHERE id_antecedent = ?
                """;

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche de l'antécédent", e);
        }

        return null;
    }

    @Override
    public AntecedentMedical update(AntecedentMedical antecedent) {

        String sql = """
                UPDATE antecedent_medical
                SET type_antecedent = ?,
                    description = ?,
                    date_debut = ?,
                    observations = ?
                WHERE id_antecedent = ?
                """;

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, antecedent.getTypeAntecedent());
            ps.setString(2, antecedent.getDescription());

            if (antecedent.getDateDebut() != null) {
                ps.setDate(3, Date.valueOf(antecedent.getDateDebut()));
            } else {
                ps.setNull(3, Types.DATE);
            }

            ps.setString(4, antecedent.getObservations());
            ps.setLong(5, antecedent.getId());

            ps.executeUpdate();

            return antecedent;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la modification de l'antécédent", e);
        }
    }

    @Override
    public void deleteById(Long id) {

        String sql = """
                DELETE FROM antecedent_medical
                WHERE id_antecedent = ?
                """;

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la suppression de l'antécédent", e);
        }
    }

    private AntecedentMedical mapResultSet(ResultSet rs)
            throws SQLException {

        AntecedentMedical antecedent = new AntecedentMedical();

        antecedent.setId(rs.getLong("id_antecedent"));
        antecedent.setDossierId(rs.getLong("dossier_id"));
        antecedent.setTypeAntecedent(rs.getString("type_antecedent"));
        antecedent.setDescription(rs.getString("description"));

        Date dateDebut = rs.getDate("date_debut");

        if (dateDebut != null) {
            antecedent.setDateDebut(dateDebut.toLocalDate());
        }

        antecedent.setObservations(rs.getString("observations"));

        Timestamp timestamp = rs.getTimestamp("date_enregistrement");

        if (timestamp != null) {
            antecedent.setDateEnregistrement(
                    timestamp.toLocalDateTime());
        }

        return antecedent;
    }
}
