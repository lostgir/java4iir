package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.repository.api.FactureRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FactureRepositoryImpl implements FactureRepository {

    private final JdbcConnectionFactory connectionFactory;

    public FactureRepositoryImpl() {
        this(JdbcConnectionFactory.getInstance());
    }

    public FactureRepositoryImpl(JdbcConnectionFactory connectionFactory) {
        this.connectionFactory = java.util.Objects.requireNonNull(connectionFactory);
    }

    @Override
    public List<FactureDTO> findFacturesAvecPaiements(Long patientId) {

        String sql = """
            SELECT f.id_facture, f.date_facture, f.montant_total, f.statut,
                   COALESCE(SUM(p.montant), 0) AS montant_paye
            FROM facture f
            LEFT JOIN paiement p ON p.facture_id = f.id_facture AND p.statut = 'PAYE'
            WHERE f.patient_id = ?
            GROUP BY f.id_facture, f.date_facture, f.montant_total, f.statut
            ORDER BY f.date_facture DESC, f.id_facture DESC
            """;

        List<FactureDTO> factures = new ArrayList<>();
        try (Connection cn = connectionFactory.createConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    factures.add(FactureDTO.builder()
                            .id(rs.getLong("id_facture"))
                            .dateFacture(rs.getDate("date_facture").toLocalDate())
                            .montantTotal(rs.getBigDecimal("montant_total"))
                            .montantPaye(rs.getBigDecimal("montant_paye"))
                            .statut(rs.getString("statut"))
                            .build());
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors du chargement des factures du patient", e);
        }
        return factures;
    }
}
