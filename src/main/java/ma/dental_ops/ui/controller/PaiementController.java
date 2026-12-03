package ma.dental_ops.ui.controller;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaiementController {

    private final Connection connection;

    public PaiementController(Connection connection) {
        this.connection = connection;
    }

    public static class FactureOption {
        public long id;
        public String patient;
        public BigDecimal total;
        public BigDecimal dejaPaye;

        public FactureOption(long id, String patient,
                             BigDecimal total, BigDecimal dejaPaye) {
            this.id = id;
            this.patient = patient;
            this.total = total;
            this.dejaPaye = dejaPaye;
        }

        public BigDecimal reste() {
            return total.subtract(dejaPaye);
        }

        @Override
        public String toString() {
            return "Facture #" + id + " - " + patient
                    + " - Reste : " + reste() + " MAD";
        }
    }

    public List<FactureOption> getFactures() throws SQLException {
        List<FactureOption> liste = new ArrayList<>();

        String sql = """
            SELECT f.id_facture,
                   CONCAT(p.nom, ' ', p.prenom) AS patient,
                   f.montant_total,
                   COALESCE(SUM(
                       CASE WHEN pay.statut = 'PAYE'
                       THEN pay.montant ELSE 0 END
                   ), 0) AS deja_paye
            FROM facture f
            JOIN patient p ON p.id_patient = f.patient_id
            LEFT JOIN paiement pay ON pay.facture_id = f.id_facture
            WHERE f.statut <> 'ANNULEE'
            GROUP BY f.id_facture, p.nom, p.prenom, f.montant_total
            HAVING f.montant_total > deja_paye
            ORDER BY f.date_facture DESC
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new FactureOption(
                        rs.getLong("id_facture"),
                        rs.getString("patient"),
                        rs.getBigDecimal("montant_total"),
                        rs.getBigDecimal("deja_paye")
                ));
            }
        }

        return liste;
    }

    public BigDecimal getReste(long factureId) throws SQLException {
        String sql = """
            SELECT f.montant_total -
                   COALESCE(SUM(
                       CASE WHEN p.statut = 'PAYE'
                       THEN p.montant ELSE 0 END
                   ), 0) AS reste
            FROM facture f
            LEFT JOIN paiement p ON p.facture_id = f.id_facture
            WHERE f.id_facture = ?
            GROUP BY f.id_facture, f.montant_total
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, factureId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Facture introuvable.");
                }
                return rs.getBigDecimal("reste");
            }
        }
    }

    public void encaisser(long factureId, BigDecimal montant,
                          String mode) throws SQLException {

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Le montant doit être positif.");
        }

        if (!List.of("ESPECES", "CARTE", "VIREMENT").contains(mode)) {
            throw new SQLException("Mode de paiement invalide.");
        }

        boolean ancienAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);

        try {
            BigDecimal total;

            String verrou = """
                SELECT montant_total, statut
                FROM facture
                WHERE id_facture = ?
                FOR UPDATE
            """;

            try (PreparedStatement ps = connection.prepareStatement(verrou)) {
                ps.setLong(1, factureId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Facture introuvable.");
                    }

                    if ("ANNULEE".equals(rs.getString("statut"))) {
                        throw new SQLException("Cette facture est annulée.");
                    }

                    total = rs.getBigDecimal("montant_total");
                }
            }

            BigDecimal dejaPaye = BigDecimal.ZERO;

            String somme = """
                SELECT COALESCE(SUM(montant), 0)
                FROM paiement
                WHERE facture_id = ? AND statut = 'PAYE'
            """;

            try (PreparedStatement ps = connection.prepareStatement(somme)) {
                ps.setLong(1, factureId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        dejaPaye = rs.getBigDecimal(1);
                    }
                }
            }

            BigDecimal reste = total.subtract(dejaPaye);

            if (montant.compareTo(reste) > 0) {
                throw new SQLException(
                        "Montant supérieur au reste à payer : " + reste + " MAD"
                );
            }

            String insertion = """
                INSERT INTO paiement
                (facture_id, montant, date_paiement, mode_paiement, statut)
                VALUES (?, ?, CURRENT_DATE, ?, 'PAYE')
            """;

            try (PreparedStatement ps = connection.prepareStatement(insertion)) {
                ps.setLong(1, factureId);
                ps.setBigDecimal(2, montant);
                ps.setString(3, mode);
                ps.executeUpdate();
            }

            if (dejaPaye.add(montant).compareTo(total) >= 0) {
                String update = """
                    UPDATE facture
                    SET statut = 'PAYEE'
                    WHERE id_facture = ?
                """;

                try (PreparedStatement ps = connection.prepareStatement(update)) {
                    ps.setLong(1, factureId);
                    ps.executeUpdate();
                }
            }

            connection.commit();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(ancienAutoCommit);
        }
    }
}