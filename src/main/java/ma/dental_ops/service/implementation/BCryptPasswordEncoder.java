package ma.dental_ops.service.implementation;

import ma.dental_ops.service.api.PasswordEncoder;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

/**
 * Implémentation BCrypt de {@link PasswordEncoder}, coût 12 par défaut (PV-09).
 */
public final class BCryptPasswordEncoder implements PasswordEncoder {

    /** Coût BCrypt retenu par le cahier des charges (PV-09). */
    public static final int COUT_PAR_DEFAUT = 12;

    /** BCrypt n'utilise que les 72 premiers octets d'un mot de passe. */
    public static final int LONGUEUR_MAX_OCTETS = 72;

    private final int cout;

    public BCryptPasswordEncoder() {
        this(COUT_PAR_DEFAUT);
    }

    public BCryptPasswordEncoder(int cout) {
        if (cout < 4 || cout > 31) {
            throw new IllegalArgumentException("Le coût BCrypt doit être compris entre 4 et 31.");
        }
        this.cout = cout;
    }

    @Override
    public String encode(String motDePasseClair) {
        if (motDePasseClair == null || motDePasseClair.isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire.");
        }
        if (motDePasseClair.getBytes(StandardCharsets.UTF_8).length > LONGUEUR_MAX_OCTETS) {
            throw new IllegalArgumentException("Le mot de passe ne doit pas dépasser 72 caractères.");
        }
        return BCrypt.hashpw(motDePasseClair, BCrypt.gensalt(cout));
    }

    @Override
    public boolean matches(String motDePasseClair, String hash) {
        if (motDePasseClair == null || motDePasseClair.isEmpty() || hash == null || hash.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(motDePasseClair, hash);
        } catch (RuntimeException hashInvalide) {
            // Hachage stocké corrompu ou dans un autre format : refus, sans plantage.
            return false;
        }
    }
}
