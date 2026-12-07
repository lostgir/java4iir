
package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Paiement;
import ma.dental_ops.repository.api.PaiementRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PaiementRepositoryImpl implements PaiementRepository {

    @Override
    public Paiement save(Paiement paiement) {

        String insertSql = """
                INSERT INTO paiement
                (facture_id, montant, date_paiement, mode_paiement, statut)
                VALUES (?, ?, ?, ?, ?)
                """;

        String updateSql = """
                UPDATE facture
                SET statut = 'PAYEE'
                WHERE id_facture = ?
                AND statut = 'EN_ATTENTE'
                """;

        try (Connection connection =
                     JdbcConnectionFactory.getInstance().createConnection()) {

            connection.setAutoCommit(false);

            try {

                // 1. Enregistrer le paiement
                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertSql,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    statement.setLong(1, paiement.getFactureId());
                    statement.setBigDecimal(2, paiement.getMontant());
                    statement.setDate(
                            3,
                            java.sql.Date.valueOf(
                                    paiement.getDatePaiement()
                            )
                    );
                    statement.setString(4, paiement.getModePaiement());
                    statement.setString(5, "PAYE");

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next()) {
                            paiement.setId(keys.getLong(1));
                        }
                    }
                }

                // 2. Mettre à jour le statut de la facture
                try (PreparedStatement statement =
                             connection.prepareStatement(updateSql)) {

                    statement.setLong(1, paiement.getFactureId());

                    int lignes = statement.executeUpdate();

                    if (lignes != 1) {
                        throw new SQLException(
                                "Facture introuvable ou déjà payée"
                        );
                    }
                }

                // 3. Valider la transaction
                connection.commit();

                paiement.setStatut("PAYE");

                return paiement;

            } catch (Exception e) {

                // Annuler les opérations en cas d'erreur
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw new RuntimeException(
                        "Échec de l'encaissement : transaction annulée",
                        e
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de l'encaissement du paiement",
                    e
            );
        }
    }

    @Override
    public Paiement findByFactureId(Long factureId) {

        String sql = """
                SELECT *
                FROM paiement
                WHERE facture_id = ?
                """;

        try (Connection connection =
                     JdbcConnectionFactory.getInstance().createConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, factureId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {

                    Paiement paiement = new Paiement();

                    paiement.setId(rs.getLong("id_paiement"));
                    paiement.setFactureId(rs.getLong("facture_id"));
                    paiement.setMontant(rs.getBigDecimal("montant"));

                    paiement.setDatePaiement(
                            rs.getDate("date_paiement").toLocalDate()
                    );

                    paiement.setModePaiement(
                            rs.getString("mode_paiement")
                    );

                    paiement.setStatut(rs.getString("statut"));

                    return paiement;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erreur lors de la recherche du paiement",
                    e
            );
        }

        return null;
    }
}
