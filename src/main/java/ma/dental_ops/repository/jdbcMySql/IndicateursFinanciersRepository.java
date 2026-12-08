package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.dto.TableauDeBordFinancier;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public final class IndicateursFinanciersRepository {
    public TableauDeBordFinancier lire(LocalDate debut, LocalDate fin, boolean inclureTotaux) {
        try (Connection connexion = JdbcConnectionFactory.getInstance().createConnection()) {
            return lire(connexion, debut, fin, inclureTotaux);
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de lire les indicateurs financiers.", e);
        }
    }

    static TableauDeBordFinancier lire(Connection connexion, LocalDate debut, LocalDate fin,
                                        boolean inclureTotaux) throws SQLException {
        String colonnes = inclureTotaux ? """
                , COALESCE(SUM(montant), 0) AS recettes,
                (SELECT COALESCE(SUM(montant), 0) FROM charge
                 WHERE date_charge BETWEEN ? AND ?) AS charges
                """ : "";
        String sql = "SELECT COUNT(*) AS paiements " + colonnes
                + " FROM paiement WHERE statut = 'PAYE' AND date_paiement BETWEEN ? AND ?";
        try (PreparedStatement requete = connexion.prepareStatement(sql)) {
            int index = 1;
            if (inclureTotaux) {
                requete.setObject(index++, debut);
                requete.setObject(index++, fin);
            }
            requete.setObject(index++, debut);
            requete.setObject(index, fin);
            try (ResultSet ligne = requete.executeQuery()) {
                ligne.next();
                var totaux = inclureTotaux ? new TableauDeBordFinancier.Totaux(
                        ligne.getBigDecimal("recettes"), ligne.getBigDecimal("charges")) : null;
                return new TableauDeBordFinancier(ligne.getLong("paiements"), totaux);
            }
        }
    }
}
