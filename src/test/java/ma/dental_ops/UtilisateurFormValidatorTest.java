package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.dto.utilisateur.UtilisateurCreateRequest;
import ma.dental_ops.service.api.UtilisateurFormValidator;
import ma.dental_ops.service.implementation.UtilisateurFormValidatorImpl;

public class UtilisateurFormValidatorTest extends TestCase {

    private final UtilisateurFormValidator validator = new UtilisateurFormValidatorImpl();

    private UtilisateurCreateRequest demande(String login, String motDePasse, StatutUtilisateur role) {
        return new UtilisateurCreateRequest("Alaoui", "Sara", login, "sara@dentalsoft.ma", "+212 6 11 22 33 44",
                motDePasse, motDePasse, role, null, null);
    }

    public void testSaisieValide() {
        assertTrue(validator.validerCreation(demande("sara.alaoui", "Bonjour2026", StatutUtilisateur.SECRETAIRE)).isEmpty());
    }

    public void testRegleDuMotDePasse() {
        assertTrue(validator.validerMotDePasse("Bonjour2026", "Bonjour2026").isEmpty());
        assertTrue(validator.validerMotDePasse("court1", "court1").containsKey(UtilisateurFormValidator.CHAMP_MOT_DE_PASSE));
        assertTrue(validator.validerMotDePasse("sanschiffre", "sanschiffre").containsKey(UtilisateurFormValidator.CHAMP_MOT_DE_PASSE));
        assertTrue(validator.validerMotDePasse("12345678", "12345678").containsKey(UtilisateurFormValidator.CHAMP_MOT_DE_PASSE));
        assertTrue(validator.validerMotDePasse("Bonjour2026", "Bonjour2027").containsKey(UtilisateurFormValidator.CHAMP_CONFIRMATION));
        assertTrue(validator.validerMotDePasse(null, null).containsKey(UtilisateurFormValidator.CHAMP_MOT_DE_PASSE));
    }

    public void testLoginInvalide() {
        assertTrue(validator.validerCreation(demande("a b", "Bonjour2026", StatutUtilisateur.SECRETAIRE))
                .containsKey(UtilisateurFormValidator.CHAMP_LOGIN));
        assertTrue(validator.validerCreation(demande("ab", "Bonjour2026", StatutUtilisateur.SECRETAIRE))
                .containsKey(UtilisateurFormValidator.CHAMP_LOGIN));
    }

    public void testRoleObligatoire() {
        assertTrue(validator.validerCreation(demande("sara", "Bonjour2026", null))
                .containsKey(UtilisateurFormValidator.CHAMP_ROLE));
    }
}
