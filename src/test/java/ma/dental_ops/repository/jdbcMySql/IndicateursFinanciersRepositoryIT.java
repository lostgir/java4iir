package ma.dental_ops.repository.jdbcMySql;

import org.junit.Test;
import java.math.BigDecimal;
import java.sql.DriverManager;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class IndicateursFinanciersRepositoryIT {
    @Test public void calculeLesTotauxSurLaPeriodeInclusive() throws Exception {
        LocalDate debut = LocalDate.of(2026, 12, 1);
        LocalDate fin = debut.plusDays(1);
        try (var connexion = DriverManager.getConnection("jdbc:h2:mem:;MODE=MySQL");
             var sql = connexion.createStatement()) {
            sql.execute("CREATE TABLE paiement (montant DECIMAL(10,2), date_paiement DATE, statut VARCHAR(10))");
            sql.execute("CREATE TABLE charge (montant DECIMAL(10,2), date_charge DATE)");
            var vide = IndicateursFinanciersRepository.lire(connexion, debut, fin, true);
            assertEquals(0, vide.nombrePaiements());
            assertEquals(0, vide.totaux().solde().signum());
            sql.execute("INSERT INTO paiement VALUES (150, '2026-12-01', 'PAYE'), (350, '2026-12-02', 'PAYE'),"
                    + "(200, '2026-12-02', 'ANNULE'), (800, '2026-12-03', 'PAYE')");
            sql.execute("INSERT INTO charge VALUES (100.50, '2026-12-02'), (90, '2026-11-30')");
            var periode = IndicateursFinanciersRepository.lire(connexion, debut, fin, true);
            assertEquals(2, periode.nombrePaiements());
            assertEquals(new BigDecimal("500.00"), periode.totaux().recettes());
            assertEquals(new BigDecimal("100.50"), periode.totaux().charges());
            assertEquals(new BigDecimal("399.50"), periode.totaux().solde());
            sql.execute("INSERT INTO charge VALUES (450, '2026-12-01')");
            assertEquals(new BigDecimal("-50.50"),
                    IndicateursFinanciersRepository.lire(connexion, debut, fin, true).totaux().solde());
            var limite = IndicateursFinanciersRepository.lire(connexion, debut, fin, false);
            assertEquals(2, limite.nombrePaiements());
            assertNull(limite.totaux());
        }
    }
}
