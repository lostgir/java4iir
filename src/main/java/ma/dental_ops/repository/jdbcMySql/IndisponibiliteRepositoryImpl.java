package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Indisponibilite;
import ma.dental_ops.repository.api.IndisponibiliteRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class IndisponibiliteRepositoryImpl implements IndisponibiliteRepository {

    private static final String COLONNES = "id_indisponibilite, medecin_id, debut, fin, motif";

    private final JdbcConnectionFactory connectionFactory;

    public IndisponibiliteRepositoryImpl(JdbcConnectionFactory connectionFactory) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory);
    }

    @Override
    public Indisponibilite save(Indisponibilite indisponibilite) {
        String sql = "INSERT INTO indisponibilite (medecin_id, debut, fin, motif) VALUES (?, ?, ?, ?)";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, indisponibilite.getMedecinId());
            statement.setTimestamp(2, Timestamp.valueOf(indisponibilite.getDebut()));
            statement.setTimestamp(3, Timestamp.valueOf(indisponibilite.getFin()));
            statement.setString(4, indisponibilite.getMotif());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    indisponibilite.setIdIndisponibilite(keys.getLong(1));
                }
            }
            return indisponibilite;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement de l'indisponibilité", e);
        }
    }

    @Override
    public List<Indisponibilite> findChevauchant(LocalDateTime debut, LocalDateTime fin) {
        // Deux périodes [a, b[ et [c, d[ se chevauchent si a < d et b > c.
        String sql = "SELECT " + COLONNES + " FROM indisponibilite WHERE debut < ? AND fin > ? ORDER BY debut";
        List<Indisponibilite> resultat = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(fin));
            statement.setTimestamp(2, Timestamp.valueOf(debut));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    resultat.add(mapRow(rs));
                }
            }
            return resultat;
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture des indisponibilités", e);
        }
    }

    @Override
    public Indisponibilite findById(Long id) {
        String sql = "SELECT " + COLONNES + " FROM indisponibilite WHERE id_indisponibilite = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la lecture de l'indisponibilité", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM indisponibilite WHERE id_indisponibilite = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Indisponibilité introuvable.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'indisponibilité", e);
        }
    }

    private static Indisponibilite mapRow(ResultSet rs) throws SQLException {
        return Indisponibilite.builder()
                .idIndisponibilite(rs.getLong("id_indisponibilite"))
                .medecinId(rs.getLong("medecin_id"))
                .debut(rs.getTimestamp("debut").toLocalDateTime())
                .fin(rs.getTimestamp("fin").toLocalDateTime())
                .motif(rs.getString("motif"))
                .build();
    }
}
