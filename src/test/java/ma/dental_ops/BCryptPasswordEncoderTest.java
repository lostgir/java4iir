package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.service.implementation.BCryptPasswordEncoder;

public class BCryptPasswordEncoderTest extends TestCase {

    // Coût réduit en test pour garder des tests rapides (12 en production).
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);

    public void testEncodeProduitUnHachageVerifiable() {
        String hash = encoder.encode("Admin123!");

        assertFalse("Le mot de passe ne doit jamais être stocké en clair", hash.equals("Admin123!"));
        assertTrue(hash.startsWith("$2a$04$"));
        assertTrue(encoder.matches("Admin123!", hash));
        assertFalse(encoder.matches("admin123!", hash));
    }

    public void testDeuxEncodagesDuMemeMotDePasseDifferent() {
        // Sel aléatoire : deux comptes avec le même mot de passe n'ont pas le même hachage.
        assertFalse(encoder.encode("Secret1!").equals(encoder.encode("Secret1!")));
    }

    public void testCoutParDefautEst12() {
        assertTrue(new BCryptPasswordEncoder().encode("Secret1!").startsWith("$2a$12$"));
    }

    public void testMatchesNePlantePasSurUneSaisieOuUnHachageInvalide() {
        assertFalse(encoder.matches(null, encoder.encode("x")));
        assertFalse(encoder.matches("", encoder.encode("x")));
        assertFalse(encoder.matches("x", null));
        assertFalse(encoder.matches("x", ""));
        assertFalse(encoder.matches("x", "pas-un-hachage-bcrypt"));
    }

    public void testEncodeRefuseUnMotDePasseVideOuTropLong() {
        for (String invalide : new String[]{null, "", "a".repeat(73)}) {
            try {
                encoder.encode(invalide);
                fail("Mot de passe invalide accepté");
            } catch (IllegalArgumentException expected) {
                // attendu
            }
        }
    }

    public void testCoutHorsLimitesRefuse() {
        try {
            new BCryptPasswordEncoder(3);
            fail("Un coût inférieur à 4 doit être refusé");
        } catch (IllegalArgumentException expected) {
            // attendu
        }
    }
}
