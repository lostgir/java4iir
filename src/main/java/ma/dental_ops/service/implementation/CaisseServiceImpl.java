package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.repository.api.FactureRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.api.CaisseService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class CaisseServiceImpl implements CaisseService {

    private final FactureRepository factureRepository;
    private final PatientRepository patientRepository;

    public CaisseServiceImpl(FactureRepository factureRepository, PatientRepository patientRepository) {
        this.factureRepository = Objects.requireNonNull(factureRepository);
        this.patientRepository = Objects.requireNonNull(patientRepository);
    }

    @Override
    public ResponseDTO<SituationFinanciereDTO> getSituationFinanciere(Long patientId) {
        try {
            // BF-31 : secrétaire (G) et médecin (C) peuvent consulter ; refus vérifié dans le service (BNF-01)
            Session.getInstance().exiger(Droit.CONSULTER_FINANCES);

            if (patientId == null) {
                return ResponseDTO.echec("Identifiant du patient manquant.");
            }
            Patient patient = patientRepository.findById(patientId);
            if (patient == null) {
                return ResponseDTO.echec("Patient introuvable.");
            }

            List<FactureDTO> factures = factureRepository.findFacturesAvecPaiements(patientId);

            BigDecimal totalFacture = BigDecimal.ZERO;
            BigDecimal totalPaye = BigDecimal.ZERO;
            BigDecimal reste = BigDecimal.ZERO;
            int impayees = 0;

            for (FactureDTO f : factures) {
                BigDecimal paye = f.getMontantPaye() == null ? BigDecimal.ZERO : f.getMontantPaye();
                f.setMontantPaye(paye);

                // Une facture annulée n'est plus due : elle reste affichée mais ne compte pas dans les totaux
                if ("ANNULEE".equals(f.getStatut())) {
                    f.setResteAPayer(BigDecimal.ZERO);
                    continue;
                }

                BigDecimal resteFacture = f.getMontantTotal().subtract(paye).max(BigDecimal.ZERO);
                f.setResteAPayer(resteFacture);

                totalFacture = totalFacture.add(f.getMontantTotal());
                totalPaye = totalPaye.add(paye);
                reste = reste.add(resteFacture);
                if (resteFacture.signum() > 0) {
                    impayees++;
                }
            }

            SituationFinanciereDTO situation = SituationFinanciereDTO.builder()
                    .patientId(patient.getId())
                    .nom(patient.getNom())
                    .prenom(patient.getPrenom())
                    .totalFacture(totalFacture)
                    .totalPaye(totalPaye)
                    .resteAPayer(reste)
                    .nombreFacturesImpayees(impayees)
                    .factures(List.copyOf(factures))
                    .build();

            String message = factures.isEmpty()
                    ? "Aucune facture pour ce patient."
                    : reste.signum() > 0 ? "Reste à payer : " + formaterMAD(reste) + "." : "Patient à jour de ses paiements.";
            return ResponseDTO.succes(situation, message);
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    /** Montant au format français : 550,00 MAD. */
    public static String formaterMAD(BigDecimal montant) {
        BigDecimal valeur = (montant == null ? BigDecimal.ZERO : montant).setScale(2, RoundingMode.HALF_UP);
        return String.format(Locale.FRANCE, "%,.2f MAD", valeur).replace(' ', ' ').replace(' ', ' ');
    }
}
