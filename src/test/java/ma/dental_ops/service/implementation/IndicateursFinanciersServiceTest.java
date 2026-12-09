package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.TableauDeBordFinancier;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class IndicateursFinanciersServiceTest {
    private final Session session = Session.getInstance();
    private final LocalDate jour = LocalDate.of(2026, 12, 2);
    private BigDecimal recettes = BigDecimal.ZERO;
    private final BigDecimal charges = new BigDecimal("100.50");
    private final IndicateursFinanciersService service = new IndicateursFinanciersService((debut, fin, complet) -> {
        assertEquals(jour, debut);
        assertEquals(jour, fin);
        return new TableauDeBordFinancier(recettes.signum() == 0 ? 0 : 1,
                complet ? new TableauDeBordFinancier.Totaux(recettes, charges) : null);
    });

    @Before public void connecter() {
        connecter(StatutUtilisateur.MEDECIN);
    }

    private void connecter(StatutUtilisateur role) {
        session.connecter(Utilisateur.builder().statutUtilisateur(role).build());
    }

    @After public void fermerSession() {
        session.deconnecter();
    }

    @Test public void recalculeLaMemePeriode() {
        assertEquals(new BigDecimal("-100.50"), service.calculer(jour, jour).totaux().solde());
        recettes = new BigDecimal("500.00");
        var resultat = service.calculer(jour, jour);
        assertEquals(1, resultat.nombrePaiements());
        assertEquals(new BigDecimal("399.50"), resultat.totaux().solde());
    }

    @Test public void limiteLesIndicateursDuSecretariat() {
        connecter(StatutUtilisateur.SECRETAIRE);
        recettes = BigDecimal.TEN;
        var resultat = service.calculer(jour, jour);
        assertEquals(1, resultat.nombrePaiements());
        assertNull(resultat.totaux());
    }

    @Test public void refuseUnePeriodeInvalide() {
        assertThrows(IllegalArgumentException.class, () -> service.calculer(jour.plusDays(1), jour));
        assertThrows(IllegalArgumentException.class, () -> service.calculer(null, jour));
    }

    @Test public void exigeUneSession() {
        session.deconnecter();
        assertThrows(AccesRefuseException.class, () -> service.calculer(jour, jour));
    }
}
