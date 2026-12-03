package ma.dental_ops.controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AntecedentController {

    private final Connection connection;

    public AntecedentController(Connection connection) {
        this.connection = connection;
    }

    public List<String> getPatients() throws SQLException {
        List<String> patients = new ArrayList<>();

        String sql = """
            SELECT id_patient, nom, prenom
            FROM patient
            ORDER BY nom, prenom
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                patients.add(
                        rs.getLong("id_patient") + " - " +
                                rs.getString("nom") + " " +
                                rs.getString("prenom")
                );
            }
        }
        return patients;
    }

    public void ajouter(long patientId, String libelle,
                        String categorie, String risque,
                        String commentaire) throws SQLException {

        String sqlDossier =
                "SELECT id_dossier FROM dossier_medical WHERE patient_id = ?";

        long dossierId;

        try (PreparedStatement ps = connection.prepareStatement(sqlDossier)) {
            ps.setLong(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Aucun dossier médical pour ce patient."
                    );
                }
                dossierId = rs.getLong("id_dossier");
            }
        }

        connection.setAutoCommit(false);

        try {
            long antecedentId;

            String recherche = """
                SELECT id_antecedent
                FROM antecedent
                WHERE libelle = ? AND categorie = ?
            """;

            try (PreparedStatement ps = connection.prepareStatement(recherche)) {
                ps.setString(1, libelle);
                ps.setString(2, categorie);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        antecedentId = rs.getLong(1);
                    } else {
                        String insert = """
                            INSERT INTO antecedent(libelle, categorie)
                            VALUES (?, ?)
                        """;

                        try (PreparedStatement ins =
                                     connection.prepareStatement(
                                             insert, Statement.RETURN_GENERATED_KEYS)) {
                            ins.setString(1, libelle);
                            ins.setString(2, categorie);
                            ins.executeUpdate();

                            try (ResultSet keys = ins.getGeneratedKeys()) {
                                if (!keys.next()) {
                                    throw new SQLException(
                                            "Création de l'antécédent impossible."
                                    );
                                }
                                antecedentId = keys.getLong(1);
                            }
                        }
                    }
                }
            }

            String association = """
                INSERT INTO dossier_antecedent
                (dossier_id, antecedent_id, niveau_risque, commentaire, actif)
                VALUES (?, ?, ?, ?, TRUE)
                ON DUPLICATE KEY UPDATE
                niveau_risque = VALUES(niveau_risque),
                commentaire = VALUES(commentaire),
                actif = TRUE
            """;

            try (PreparedStatement ps = connection.prepareStatement(association)) {
                ps.setLong(1, dossierId);
                ps.setLong(2, antecedentId);
                ps.setString(3, risque);
                ps.setString(4, commentaire);
                ps.executeUpdate();
            }

            connection.commit();

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void supprimer(long patientId, long antecedentId)
            throws SQLException {

        String sql = """
            UPDATE dossier_antecedent da
            JOIN dossier_medical dm ON dm.id_dossier = da.dossier_id
            SET da.actif = FALSE
            WHERE dm.patient_id = ? AND da.antecedent_id = ?
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);
            ps.setLong(2, antecedentId);
            ps.executeUpdate();
        }
    }

    public List<Object[]> getAntecedents(long patientId)
            throws SQLException {

        List<Object[]> lignes = new ArrayList<>();

        String sql = """
            SELECT a.id_antecedent, a.libelle, a.categorie,
                   da.niveau_risque, da.commentaire
            FROM dossier_antecedent da
            JOIN dossier_medical dm ON dm.id_dossier = da.dossier_id
            JOIN antecedent a ON a.id_antecedent = da.antecedent_id
            WHERE dm.patient_id = ? AND da.actif = TRUE
            ORDER BY a.libelle
        """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, patientId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lignes.add(new Object[]{
                            rs.getLong("id_antecedent"),
                            rs.getString("libelle"),
                            rs.getString("categorie"),
                            rs.getString("niveau_risque"),
                            rs.getString("commentaire")
                    });
                }
            }
        }
        return lignes;
    }
}