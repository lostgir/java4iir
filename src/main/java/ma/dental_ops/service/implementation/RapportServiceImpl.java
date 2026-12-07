package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.dto.RapportFinancierDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.repository.api.RapportRepository;
import ma.dental_ops.service.api.RapportService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class RapportServiceImpl implements RapportService {

    /** Au-delà, le rapport devient illisible et la requête coûteuse. */
    static final int JOURS_MAX = 366;

    private final RapportRepository repository;

    public RapportServiceImpl(RapportRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public ResponseDTO<RapportFinancierDTO> genererRapport(LocalDate debut, LocalDate fin) {
        try {
            // Recettes et charges : il faut voir les finances ET gérer les charges (médecin)
            Session.getInstance().exiger(Droit.CONSULTER_FINANCES);
            Session.getInstance().exiger(Droit.GERER_CHARGES);

            if (debut == null || fin == null) {
                return ResponseDTO.echec("Saisissez les deux dates.");
            }
            if (debut.isAfter(fin)) {
                return ResponseDTO.echec("La date de début doit être antérieure à la date de fin.");
            }
            if (debut.plusDays(JOURS_MAX).isBefore(fin)) {
                return ResponseDTO.echec("La période ne peut pas dépasser un an.");
            }

            List<RapportFinancierDTO.Ligne> recettes = repository.findRecettes(debut, fin);
            List<RapportFinancierDTO.Ligne> charges = repository.findCharges(debut, fin);
            BigDecimal totalRecettes = somme(recettes);
            BigDecimal totalCharges = somme(charges);

            List<RapportFinancierDTO.Ligne> lignes = new ArrayList<>(recettes);
            lignes.addAll(charges);
            lignes.sort(Comparator.comparing(RapportFinancierDTO.Ligne::date).reversed());

            RapportFinancierDTO rapport = RapportFinancierDTO.builder()
                    .debut(debut)
                    .fin(fin)
                    .totalRecettes(totalRecettes)
                    .totalCharges(totalCharges)
                    .solde(totalRecettes.subtract(totalCharges))
                    .lignes(List.copyOf(lignes))
                    .build();
            String message = lignes.isEmpty()
                    ? "Aucune recette ni charge sur la période."
                    : recettes.size() + " recette(s), " + charges.size() + " charge(s).";
            return ResponseDTO.succes(rapport, message);
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    private static BigDecimal somme(List<RapportFinancierDTO.Ligne> lignes) {
        return lignes.stream()
                .map(RapportFinancierDTO.Ligne::montant)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
