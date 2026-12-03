
package ma.dental_ops;

import ma.dental_ops.domain.Acte;
import ma.dental_ops.repository.jdbcMySql.ActeRepositoryImpl;

import java.math.BigDecimal;

public class TestActeRepository {

    public static void main(String[] args) {

        ma.dental_ops.repository.api.ActeRepository repository = ma.dental_ops.config.ApplicationContext.getInstance().getBean(ma.dental_ops.repository.api.ActeRepository.class);

        Acte acte = Acte.builder()
                .libelle("Blanchiment dentaire")
                .description("Nettoyage dentaire")
                .prix(new BigDecimal("300.00"))
                .dureeMinutes(30)
                .build();

        repository.save(acte);

        System.out.println("Acte ajouté : " + acte);

        System.out.println("Liste des actes :");
        repository.findAll().forEach(System.out::println);
    }
}
