package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.enums.ModePaiement;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.dto.CaisseJourDTO;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.FactureRequestDTO;
import ma.dental_ops.dto.LigneFactureDTO;
import ma.dental_ops.dto.PaiementDTO;
import ma.dental_ops.dto.PaiementRequestDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.repository.api.FactureRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.api.CaisseService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class CaisseServiceImpl implements CaisseService {

    private static final String PAYEE = "PAYEE";
    private static final String ANNULEE = "ANNULEE";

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
                calculerReste(f);
                // Une facture annulée n'est plus due : elle reste affichée mais ne compte pas dans les totaux
                if (ANNULEE.equals(f.getStatut())) {
                    continue;
                }
                totalFacture = totalFacture.add(f.getMontantTotal());
                totalPaye = totalPaye.add(f.getMontantPaye());
                reste = reste.add(f.getResteAPayer());
                if (f.getResteAPayer().signum() > 0) {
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

    @Override
    public ResponseDTO<FactureDTO> creerFacture(FactureRequestDTO demande) {
        try {
            // Le médecin consulte seulement la facturation (PV-07) : seule la secrétaire facture
            Session.getInstance().exiger(Droit.GERER_FINANCES);

            if (demande == null || demande.getPatientId() == null) {
                return ResponseDTO.echec("Choisissez un patient.");
            }
            Patient patient = patientRepository.findById(demande.getPatientId());
            if (patient == null) {
                return ResponseDTO.echec("Patient introuvable.");
            }
            if (patient.isArchive()) {
                return ResponseDTO.echec("Ce patient est archivé : impossible de lui créer une facture.");
            }
            if (demande.getLignes() == null || demande.getLignes().isEmpty()) {
                return ResponseDTO.echec("Ajoutez au moins une ligne à la facture.");
            }

            List<LigneFactureDTO> lignes = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;
            for (LigneFactureDTO ligne : demande.getLignes()) {
                String designation = ligne.getDesignation() == null ? "" : ligne.getDesignation().trim();
                if (designation.isEmpty()) {
                    return ResponseDTO.echec("Chaque ligne doit avoir une désignation.");
                }
                if (designation.length() > 200) {
                    return ResponseDTO.echec("Désignation trop longue (200 caractères maximum).");
                }
                if (ligne.getQuantite() < 1) {
                    return ResponseDTO.echec("La quantité doit être au moins 1 (" + designation + ").");
                }
                BigDecimal prix = ligne.getPrixUnitaire();
                if (prix == null || prix.signum() < 0) {
                    return ResponseDTO.echec("Le prix doit être positif (" + designation + ").");
                }
                if (prix.stripTrailingZeros().scale() > 2) {
                    return ResponseDTO.echec("Le prix a au plus 2 décimales (" + designation + ").");
                }
                prix = prix.setScale(2, RoundingMode.UNNECESSARY);
                lignes.add(new LigneFactureDTO(designation, ligne.getQuantite(), prix));
                total = total.add(prix.multiply(BigDecimal.valueOf(ligne.getQuantite())));
            }
            if (total.signum() <= 0) {
                return ResponseDTO.echec("Le total de la facture doit être supérieur à 0.");
            }

            Long id = factureRepository.creerFacture(patient.getId(), LocalDate.now(), total, lignes);
            FactureDTO facture = calculerReste(factureRepository.findFactureAvecPaiements(id));
            return ResponseDTO.succes(facture, "Facture n° " + id + " créée : " + formaterMAD(total) + ".");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    @Override
    public ResponseDTO<FactureDTO> encaisserPaiement(PaiementRequestDTO demande) {
        try {
            Session.getInstance().exiger(Droit.GERER_FINANCES);

            if (demande == null || demande.getFactureId() == null) {
                return ResponseDTO.echec("Choisissez une facture.");
            }
            BigDecimal montant = demande.getMontant();
            if (montant == null || montant.signum() <= 0) {
                return ResponseDTO.echec("Le montant doit être supérieur à 0.");
            }
            if (montant.stripTrailingZeros().scale() > 2) {
                return ResponseDTO.echec("Le montant a au plus 2 décimales.");
            }
            ModePaiement mode;
            try {
                mode = ModePaiement.valueOf(String.valueOf(demande.getModePaiement()));
            } catch (IllegalArgumentException e) {
                return ResponseDTO.echec("Mode de paiement invalide.");
            }

            FactureDTO facture = factureRepository.findFactureAvecPaiements(demande.getFactureId());
            if (facture == null) {
                return ResponseDTO.echec("Facture introuvable.");
            }
            calculerReste(facture);
            if (ANNULEE.equals(facture.getStatut())) {
                return ResponseDTO.echec("Cette facture est annulée.");
            }
            if (PAYEE.equals(facture.getStatut()) || facture.getResteAPayer().signum() == 0) {
                return ResponseDTO.echec("Cette facture est déjà réglée.");
            }
            if (montant.compareTo(facture.getResteAPayer()) > 0) {
                return ResponseDTO.echec("Le montant dépasse le reste à payer ("
                        + formaterMAD(facture.getResteAPayer()) + ").");
            }

            factureRepository.enregistrerPaiement(facture.getId(), montant.setScale(2, RoundingMode.UNNECESSARY),
                    LocalDate.now(), mode.name());

            FactureDTO apres = calculerReste(factureRepository.findFactureAvecPaiements(facture.getId()));
            String message = "Paiement de " + formaterMAD(montant) + " enregistré. "
                    + (apres.getResteAPayer().signum() == 0
                    ? "Facture soldée."
                    : "Reste à payer : " + formaterMAD(apres.getResteAPayer()) + ".");
            return ResponseDTO.succes(apres, message);
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    @Override
    public ResponseDTO<FactureDTO> annulerFacture(Long factureId) {
        try {
            Session.getInstance().exiger(Droit.GERER_FINANCES);

            if (factureId == null) {
                return ResponseDTO.echec("Choisissez une facture.");
            }
            FactureDTO facture = factureRepository.findFactureAvecPaiements(factureId);
            if (facture == null) {
                return ResponseDTO.echec("Facture introuvable.");
            }
            if (ANNULEE.equals(facture.getStatut())) {
                return ResponseDTO.echec("Cette facture est déjà annulée.");
            }
            BigDecimal paye = facture.getMontantPaye() == null ? BigDecimal.ZERO : facture.getMontantPaye();
            if (paye.signum() > 0) {
                return ResponseDTO.echec("Impossible d'annuler une facture qui a déjà des paiements.");
            }

            factureRepository.updateStatut(factureId, ANNULEE);
            facture.setStatut(ANNULEE);
            return ResponseDTO.succes(calculerReste(facture), "Facture n° " + factureId + " annulée.");
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    @Override
    public ResponseDTO<CaisseJourDTO> getCaisseDuJour(LocalDate date) {
        try {
            Session.getInstance().exiger(Droit.CONSULTER_FINANCES);

            LocalDate jour = date == null ? LocalDate.now() : date;
            List<PaiementDTO> paiements = factureRepository.findPaiementsDuJour(jour);

            Map<String, BigDecimal> parMode = new LinkedHashMap<>();
            for (ModePaiement mode : ModePaiement.values()) {
                parMode.put(mode.name(), BigDecimal.ZERO);
            }
            BigDecimal total = BigDecimal.ZERO;
            for (PaiementDTO p : paiements) {
                total = total.add(p.getMontant());
                parMode.merge(p.getModePaiement(), p.getMontant(), BigDecimal::add);
            }

            CaisseJourDTO caisse = CaisseJourDTO.builder()
                    .date(jour)
                    .totalEncaisse(total)
                    .nombrePaiements(paiements.size())
                    .totalParMode(parMode)
                    .paiements(List.copyOf(paiements))
                    .build();
            String message = paiements.isEmpty()
                    ? "Aucun encaissement ce jour."
                    : paiements.size() + " paiement(s) : " + formaterMAD(total) + ".";
            return ResponseDTO.succes(caisse, message);
        } catch (RuntimeException e) {
            return ResponseDTO.echec(e.getMessage());
        }
    }

    /** Complète montantPaye (0 si absent) et resteAPayer (0 pour une facture annulée). */
    private static FactureDTO calculerReste(FactureDTO f) {
        BigDecimal paye = f.getMontantPaye() == null ? BigDecimal.ZERO : f.getMontantPaye();
        f.setMontantPaye(paye);
        f.setResteAPayer(ANNULEE.equals(f.getStatut())
                ? BigDecimal.ZERO
                : f.getMontantTotal().subtract(paye).max(BigDecimal.ZERO));
        return f;
    }

    /** Montant au format français : 550,00 MAD. */
    public static String formaterMAD(BigDecimal montant) {
        BigDecimal valeur = (montant == null ? BigDecimal.ZERO : montant).setScale(2, RoundingMode.HALF_UP);
        return String.format(Locale.FRANCE, "%,.2f MAD", valeur).replace(' ', ' ').replace(' ', ' ');
    }
}
