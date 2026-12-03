package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.LigneFactureDTO;
import ma.dental_ops.dto.PaiementDTO;
import ma.dental_ops.repository.api.FactureRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FactureRepositoryImpl implements FactureRepository {

    private static final String SELECT_FACTURE = """
            SELECT f.id_facture, f.patient_id, f.date_facture, f.montant_total, f.statut,
                   COALESCE(SUM(p.montant), 0) AS montant_paye
            FROM facture f
            LEFT JOIN paiement p ON p.facture_id = f.id_facture AND p.statut = 'PAYE'
            """;
    private static final String GROUP_BY = " GROUP BY f.id_facture, f.patient_id, f.date_facture, f.montant_total, f.statut ";

    private final JdbcConnectionFactory connectionFactory;

    public FactureRepositoryImpl() {
        this(JdbcConnectionFactory.getInstance());
    }

    public FactureRepositoryImpl(JdbcConnectionFactory connectionFactory) {
        this.connectionFactory = java.util.Objects.requireNonNull(connectionFactory);
    }

    @Override
    public List<FactureDTO> findFacturesAvecPaiements(Long patientId) {
        String sql = SELECT_FACTURE + " WHERE f.patient_id = ? " + GROUP_BY
                + " ORDER BY f.date_facture DESC, f.id_facture DESC";

        List<FactureDTO> factures = new ArrayList<>();
        try (Connection cn = connectionFactory.createConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    factures.add(mapFacture(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des factures du patient", e);
        }
        return factures;
    }

    @Override
    public FactureDTO findFactureAvecPaiements(Long factureId) {
        String sql = SELECT_FACTURE + " WHERE f.id_facture = ? " + GROUP_BY;
        try (Connection cn = connectionFactory.createConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, factureId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapFacture(rs) : null;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement de la facture", e);
        }
    }

    @Override
    public Long creerFacture(Long patientId, LocalDate dateFacture, BigDecimal montantTotal,
                             List<LigneFactureDTO> lignes) {
        String sqlFacture = "INSERT INTO facture (patient_id, date_facture, montant_total, statut) VALUES (?, ?, ?, 'EN_ATTENTE')";
        String sqlLigne = "INSERT INTO detail_facture (facture_id, designation, quantite, prix_unitaire) VALUES (?, ?, ?, ?)";

        try (Connection cn = connectionFactory.createConnection()) {
            cn.setAutoCommit(false);
            try {
                long factureId;
                try (PreparedStatement ps = cn.prepareStatement(sqlFacture, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, patientId);
                    ps.setDate(2, Date.valueOf(dateFacture));
                    ps.setBigDecimal(3, montantTotal);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Identifiant de facture non généré");
                        }
                        factureId = keys.getLong(1);
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(sqlLigne)) {
                    for (LigneFactureDTO ligne : lignes) {
                        ps.setLong(1, factureId);
                        ps.setString(2, ligne.getDesignation());
                        ps.setInt(3, ligne.getQuantite());
                        ps.setBigDecimal(4, ligne.getPrixUnitaire());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                cn.commit();
                return factureId;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de la facture", e);
        }
    }

    @Override
    public void enregistrerPaiement(Long factureId, BigDecimal montant, LocalDate datePaiement, String modePaiement) {
        String sqlVerrou = "SELECT montant_total, statut FROM facture WHERE id_facture = ? FOR UPDATE";
        String sqlPaye = "SELECT COALESCE(SUM(montant), 0) FROM paiement WHERE facture_id = ? AND statut = 'PAYE'";
        String sqlInsert = "INSERT INTO paiement (facture_id, montant, date_paiement, mode_paiement, statut) VALUES (?, ?, ?, ?, 'PAYE')";
        String sqlSoldee = "UPDATE facture SET statut = 'PAYEE' WHERE id_facture = ?";

        try (Connection cn = connectionFactory.createConnection()) {
            cn.setAutoCommit(false);
            try {
                // Verrou sur la facture : deux encaissements simultanés ne peuvent pas dépasser le total
                BigDecimal total;
                try (PreparedStatement ps = cn.prepareStatement(sqlVerrou)) {
                    ps.setLong(1, factureId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Facture introuvable.");
                        }
                        if (!"EN_ATTENTE".equals(rs.getString("statut"))) {
                            throw new IllegalStateException("Cette facture n'accepte plus de paiement.");
                        }
                        total = rs.getBigDecimal("montant_total");
                    }
                }
                BigDecimal dejaPaye;
                try (PreparedStatement ps = cn.prepareStatement(sqlPaye)) {
                    ps.setLong(1, factureId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        dejaPaye = rs.getBigDecimal(1);
                    }
                }
                BigDecimal reste = total.subtract(dejaPaye);
                if (montant.compareTo(reste) > 0) {
                    throw new IllegalStateException("Le montant dépasse le reste à payer.");
                }

                try (PreparedStatement ps = cn.prepareStatement(sqlInsert)) {
                    ps.setLong(1, factureId);
                    ps.setBigDecimal(2, montant);
                    ps.setDate(3, Date.valueOf(datePaiement));
                    ps.setString(4, modePaiement);
                    ps.executeUpdate();
                }
                if (montant.compareTo(reste) == 0) {
                    try (PreparedStatement ps = cn.prepareStatement(sqlSoldee)) {
                        ps.setLong(1, factureId);
                        ps.executeUpdate();
                    }
                }
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement du paiement", e);
        }
    }

    @Override
    public void updateStatut(Long factureId, String statut) {
        String sql = "UPDATE facture SET statut = ? WHERE id_facture = ?";
        try (Connection cn = connectionFactory.createConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setLong(2, factureId);
            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("Facture introuvable.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour de la facture", e);
        }
    }

    @Override
    public List<PaiementDTO> findPaiementsDuJour(LocalDate date) {
        String sql = """
            SELECT p.id_paiement, p.facture_id, p.montant, p.date_paiement, p.mode_paiement,
                   pa.id_patient, pa.nom, pa.prenom
            FROM paiement p
            JOIN facture f ON f.id_facture = p.facture_id
            JOIN patient pa ON pa.id_patient = f.patient_id
            WHERE p.date_paiement = ? AND p.statut = 'PAYE'
            ORDER BY p.id_paiement DESC
            """;

        List<PaiementDTO> paiements = new ArrayList<>();
        try (Connection cn = connectionFactory.createConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    paiements.add(PaiementDTO.builder()
                            .id(rs.getLong("id_paiement"))
                            .factureId(rs.getLong("facture_id"))
                            .patientId(rs.getLong("id_patient"))
                            .patient(rs.getString("prenom") + " " + rs.getString("nom"))
                            .datePaiement(rs.getDate("date_paiement").toLocalDate())
                            .montant(rs.getBigDecimal("montant"))
                            .modePaiement(rs.getString("mode_paiement"))
                            .build());
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des encaissements du jour", e);
        }
        return paiements;
    }

    private static FactureDTO mapFacture(ResultSet rs) throws SQLException {
        return FactureDTO.builder()
                .id(rs.getLong("id_facture"))
                .patientId(rs.getLong("patient_id"))
                .dateFacture(rs.getDate("date_facture").toLocalDate())
                .montantTotal(rs.getBigDecimal("montant_total"))
                .montantPaye(rs.getBigDecimal("montant_paye"))
                .statut(rs.getString("statut"))
                .build();
    }
}
