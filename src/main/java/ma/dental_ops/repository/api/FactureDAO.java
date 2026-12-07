package ma.dental_ops.repository.api;

import ma.dental_ops.domain.Facture;
import ma.dental_ops.dto.ConsultationFacturable;
import ma.dental_ops.dto.SourceFacture;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Les méthodes transactionnelles utilisent la connexion et les verrous détenus par le service. */
public interface FactureDAO {
    SourceFacture verrouillerSource(Connection cn, Long consultationId) throws SQLException;
    Facture lire(Connection cn, Long factureId, boolean verrouiller) throws SQLException;
    Facture parConsultation(Connection cn, Long consultationId) throws SQLException;
    int reserverSequence(Connection cn, int annee) throws SQLException;
    Long inserer(Connection cn, Facture facture) throws SQLException;
    void valider(Connection cn, Long factureId) throws SQLException;
    boolean contientPaiement(Connection cn, Long factureId) throws SQLException;
    void annuler(Connection cn, Long factureId, String motif) throws SQLException;
    List<ConsultationFacturable> consultationsValidees(Connection cn) throws SQLException;
    List<Facture> lister(Connection cn) throws SQLException;
}
