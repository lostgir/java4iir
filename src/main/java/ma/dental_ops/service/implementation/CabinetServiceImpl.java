package ma.dental_ops.service.implementation;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Cabinet;
import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.repository.api.CabinetRepository;
import ma.dental_ops.service.api.CabinetService;
import ma.dental_ops.service.shared.exception.ValidationException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public class CabinetServiceImpl implements CabinetService {

    public static final String CHAMP_NOM = "nom";
    public static final String CHAMP_TELEPHONE = "telephone";
    public static final String CHAMP_EMAIL = "email";
    public static final String CHAMP_ADRESSE = "adresse";
    public static final String CHAMP_LOGO = "logo";

    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}");
    private static final Pattern TELEPHONE = Pattern.compile("\\+?[0-9][0-9 ()-]{6,19}");

    private final CabinetRepository cabinetRepository;

    public CabinetServiceImpl(CabinetRepository cabinetRepository) {
        this.cabinetRepository = Objects.requireNonNull(cabinetRepository);
    }

    @Override
    public CabinetDto getParametres() {
        Cabinet cabinet = cabinetRepository.find();
        return cabinet == null ? new CabinetDto("", "", "", "", "") : CabinetDto.depuis(cabinet);
    }

    @Override
    public CabinetDto enregistrerParametres(CabinetDto p) {
        Session.getInstance().exiger(Droit.GERER_UTILISATEURS);

        Map<String, String> erreurs = new LinkedHashMap<>();
        if (p == null || p.nom() == null || p.nom().isBlank()) {
            erreurs.put(CHAMP_NOM, "Le nom du cabinet est obligatoire.");
        } else if (p.nom().trim().length() > 150) {
            erreurs.put(CHAMP_NOM, "Le nom ne doit pas dépasser 150 caractères.");
        }
        if (p != null) {
            if (p.adresse() != null && p.adresse().trim().length() > 255) {
                erreurs.put(CHAMP_ADRESSE, "L'adresse ne doit pas dépasser 255 caractères.");
            }
            if (!vide(p.telephone()) && !TELEPHONE.matcher(p.telephone().trim()).matches()) {
                erreurs.put(CHAMP_TELEPHONE, "Numéro de téléphone invalide.");
            }
            if (!vide(p.email()) && !EMAIL.matcher(p.email().trim()).matches()) {
                erreurs.put(CHAMP_EMAIL, "Adresse e-mail invalide.");
            }
            if (p.logoChemin() != null && p.logoChemin().trim().length() > 255) {
                erreurs.put(CHAMP_LOGO, "Le chemin du logo est trop long.");
            }
        }
        if (!erreurs.isEmpty()) {
            throw new ValidationException(erreurs);
        }

        Cabinet cabinet = Cabinet.builder()
                .nom(p.nom().trim())
                .adresse(nettoyer(p.adresse()))
                .telephone(nettoyer(p.telephone()))
                .email(nettoyer(p.email()))
                .logoChemin(nettoyer(p.logoChemin()))
                .build();
        cabinetRepository.save(cabinet);
        return CabinetDto.depuis(cabinet);
    }

    private static boolean vide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    private static String nettoyer(String valeur) {
        return vide(valeur) ? null : valeur.trim();
    }
}
