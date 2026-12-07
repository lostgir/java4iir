package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.service.api.LoginFormValidator;
import ma.dental_ops.service.implementation.LoginFormValidatorImpl;

import java.util.Map;

public class LoginFormValidatorTest extends TestCase {

    private final LoginFormValidator validator = new LoginFormValidatorImpl();

    public void testSaisieValide() {
        assertTrue(validator.valider("admin", "Admin123!").isEmpty());
        assertTrue(validator.estValide("  admin@dentalsoft.ma  ", "Admin123!"));
    }

    public void testErreursParChamp() {
        Map<String, String> erreurs = validator.valider("", "");

        assertEquals(2, erreurs.size());
        assertEquals(LoginFormValidatorImpl.IDENTIFIANT_OBLIGATOIRE,
                erreurs.get(LoginFormValidator.CHAMP_IDENTIFIANT));
        assertEquals(LoginFormValidatorImpl.MOT_DE_PASSE_OBLIGATOIRE,
                erreurs.get(LoginFormValidator.CHAMP_MOT_DE_PASSE));
        // L'ordre suit le formulaire : identifiant d'abord.
        assertEquals(LoginFormValidator.CHAMP_IDENTIFIANT, erreurs.keySet().iterator().next());
    }

    public void testIdentifiantObligatoire() {
        assertEquals(LoginFormValidatorImpl.IDENTIFIANT_OBLIGATOIRE,
                validator.valider(null, "x").get(LoginFormValidator.CHAMP_IDENTIFIANT));
        assertEquals(LoginFormValidatorImpl.IDENTIFIANT_OBLIGATOIRE,
                validator.valider("   ", "x").get(LoginFormValidator.CHAMP_IDENTIFIANT));
    }

    public void testMotDePasseObligatoire() {
        Map<String, String> erreurs = validator.valider("admin", null);
        assertEquals(1, erreurs.size());
        assertEquals(LoginFormValidatorImpl.MOT_DE_PASSE_OBLIGATOIRE,
                erreurs.get(LoginFormValidator.CHAMP_MOT_DE_PASSE));
    }

    public void testLongueursMaximales() {
        assertEquals(LoginFormValidatorImpl.IDENTIFIANT_TROP_LONG,
                validator.valider("a".repeat(151), "x").get(LoginFormValidator.CHAMP_IDENTIFIANT));
        assertTrue(validator.estValide("a".repeat(150), "x"));
        assertEquals(LoginFormValidatorImpl.MOT_DE_PASSE_TROP_LONG,
                validator.valider("admin", "a".repeat(73)).get(LoginFormValidator.CHAMP_MOT_DE_PASSE));
        assertTrue(validator.estValide("admin", "a".repeat(72)));
    }
}
