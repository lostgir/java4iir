package ma.dental_ops.service.api;

/**
 * Hachage et vérification des mots de passe (PV-09).
 * Les services n'appellent jamais BCrypt directement : ils passent par cette
 * interface, ce qui permet de changer d'algorithme ou de la simuler en test.
 */
public interface PasswordEncoder {

    /** Hache un mot de passe en clair (création ou changement de mot de passe). */
    String encode(String motDePasseClair);

    /**
     * Vrai si le mot de passe en clair correspond au hachage stocké.
     * Ne lève jamais d'exception : un mot de passe vide ou un hachage invalide renvoie false.
     */
    boolean matches(String motDePasseClair, String hash);
}
