package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.dto.TableauDeBordFinancier;
import ma.dental_ops.repository.jdbcMySql.IndicateursFinanciersRepository;
import java.time.LocalDate;

public final class IndicateursFinanciersService {
    @FunctionalInterface
    interface Lecture {
        TableauDeBordFinancier lire(LocalDate debut, LocalDate fin, boolean inclureTotaux);
    }

    private final Lecture repository;

    public IndicateursFinanciersService() {
        this(new IndicateursFinanciersRepository()::lire);
    }

    IndicateursFinanciersService(Lecture repository) {
        this.repository = repository;
    }

    public TableauDeBordFinancier calculer(LocalDate debut, LocalDate fin) {
        Session session = Session.getInstance();
        session.exiger(Droit.CONSULTER_FINANCES);
        if (debut == null || fin == null || debut.isAfter(fin)) {
            throw new IllegalArgumentException("Choisissez une période valide, du début à la fin.");
        }
        return repository.lire(debut, fin, session.peut(Droit.GERER_CHARGES));
    }
}
