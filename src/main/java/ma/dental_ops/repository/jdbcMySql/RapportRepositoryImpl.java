package ma.dental_ops.repository.jdbcMySql;

import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.dto.RapportFinancierDTO;
import ma.dental_ops.repository.api.RapportRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RapportRepositoryImpl implements RapportRepository {

    private final JdbcConnectionFactory connectionFactory;

    public RapportRepositoryImpl() {
        this(JdbcConnectionFactory.getInstance());
    }

    public RapportRepositoryImpl(JdbcConnectionFactory connectionFactory) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory);
    }

    @Override
    public List<RapportFinancierDTO.Ligne> findRecettes(LocalDate debut, LocalDate fin) {
        String sql = """
                SELECT p.date_paiement AS date_ligne, p.montant,
                       CONCAT('Paiement facture ', COALESCE(f.numero, CONCAT('n° ', f.id_facture)),
                              ' - ', pa.prenom, ' ', pa.nom) AS libelle
                FROM paiement p
                JOIN facture f ON f.id_facture = p.facture_id
                JOIN patient pa ON pa.id_patient = f.patient_id
                WHERE p.statut = 'PAYE' AND p.date_paiement BETWEEN ? AND ?
                ORDER BY p.date_paiement DESC, p.id_paiement DESC
                """;
        return lire(sql, "RECETTE", debut, fin, "Erreur lors du chargement des recettes");
    }

    @Override
    public List<RapportFinancierDTO.Ligne> findCharges(LocalDate debut, LocalDate fin) {
        String sql = """
                SELECT c.date_charge AS date_ligne, c.montant, c.titre AS libelle
                FROM charge c
                WHERE c.date_charge BETWEEN ? AND ?
                ORDER BY c.date_charge DESC, c.id_charge DESC
                """;
        return lire(sql, "CHARGE", debut, fin, "Erreur lors du chargement des charges");
    }

    private List<RapportFinancierDTO.Ligne> lire(String sql, String type, LocalDate debut, LocalDate fin,
                                                 String erreur) {
        List<RapportFinancierDTO.Ligne> lignes = new ArrayList<>();
        try (Connection cn = connectionFactory.createConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(debut));
            ps.setDate(2, Date.valueOf(fin));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lignes.add(new RapportFinancierDTO.Ligne(type, rs.getString("libelle"),
                            rs.getDate("date_ligne").toLocalDate(), rs.getBigDecimal("montant")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(erreur, e);
        }
        return lignes;
    }
}
