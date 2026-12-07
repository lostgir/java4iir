
package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Acte;
import ma.dental_ops.repository.api.ActeRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActeRepositoryImpl implements ActeRepository {

    private final JdbcConnectionFactory connectionFactory;

    public ActeRepositoryImpl() {
        this(JdbcConnectionFactory.getInstance());
    }

    public ActeRepositoryImpl(JdbcConnectionFactory connectionFactory) {
        this.connectionFactory = java.util.Objects.requireNonNull(connectionFactory);
    }

    @Override
    public Acte save(Acte acte) {

        String sql = """
                INSERT INTO acte
                (libelle, description, prix, duree_minutes, actif)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, acte.getLibelle());
            ps.setString(2, acte.getDescription());
            ps.setBigDecimal(3, acte.getPrix());

            if (acte.getDureeMinutes() != null) {
                ps.setInt(4, acte.getDureeMinutes());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setBoolean(5, !Boolean.FALSE.equals(acte.getActif()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    acte.setId(rs.getLong(1));
                }
            }

            return acte;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout de l'acte", e);
        }
    }

    @Override
    public Acte findById(Long id) {

        String sql = "SELECT * FROM acte WHERE id_acte = ?";

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapActe(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur de recherche de l'acte", e);
        }

        return null;
    }

    @Override
    public List<Acte> findAll() {

        List<Acte> actes = new ArrayList<>();

        String sql = "SELECT * FROM acte ORDER BY id_acte DESC";

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                actes.add(mapActe(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur de chargement des actes", e);
        }

        return actes;
    }

    @Override
    public Acte update(Acte acte) {

        String sql = """
                UPDATE acte
                SET libelle = ?, description = ?,
                    prix = ?, duree_minutes = ?, actif = ?
                WHERE id_acte = ?
                """;

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, acte.getLibelle());
            ps.setString(2, acte.getDescription());
            ps.setBigDecimal(3, acte.getPrix());

            if (acte.getDureeMinutes() != null) {
                ps.setInt(4, acte.getDureeMinutes());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setBoolean(5, !Boolean.FALSE.equals(acte.getActif()));
            ps.setLong(6, acte.getId());

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                throw new RuntimeException("Acte introuvable");
            }

            return findById(acte.getId());

        } catch (SQLException e) {
            throw new RuntimeException("Erreur de modification de l'acte", e);
        }
    }

    @Override
    public void deleteById(Long id) {

        String sql = "DELETE FROM acte WHERE id_acte = ?";

        try (Connection connection =
                     connectionFactory.createConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new RuntimeException("Acte introuvable");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur de suppression de l'acte", e);
        }
    }

    private Acte mapActe(ResultSet rs) throws SQLException {

        return Acte.builder()
                .id(rs.getLong("id_acte"))
                .libelle(rs.getString("libelle"))
                .description(rs.getString("description"))
                .prix(rs.getBigDecimal("prix"))
                .dureeMinutes(
                        (Integer) rs.getObject("duree_minutes"))
                .actif(rs.getBoolean("actif"))
                .build();
    }
}
