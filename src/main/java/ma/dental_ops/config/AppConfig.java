package ma.dental_ops.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Charge application.properties EN DEHORS du JAR (consigne du projet :
 * « maintenir la configuration de la base en dehors du JAR exécutable »).
 *
 * <p>Ordre de recherche, le premier trouvé gagne :</p>
 * <ol>
 *   <li>le chemin donné au lancement : {@code java -Ddentalsoft.config=C:\chemin\application.properties -jar DentalSoft.jar} ;</li>
 *   <li>{@code application.properties} dans le dossier courant ;</li>
 *   <li>{@code application.properties} à côté du JAR ;</li>
 *   <li>{@code application.properties} dans le classpath (lancement depuis IntelliJ, src/main/resources).</li>
 * </ol>
 */
public final class AppConfig {

    /** Option JVM qui donne le chemin du fichier de configuration. */
    public static final String CONFIG_PROPERTY = "dentalsoft.config";
    public static final String FILE_NAME = "application.properties";

    private static Properties cache;
    private static String source;

    private AppConfig() {
    }

    /** Propriétés de l'application, chargées une seule fois. */
    public static synchronized Properties load() {
        if (cache == null) {
            Properties properties = new Properties();
            source = loadInto(properties);
            cache = properties;
        }
        return cache;
    }

    /** Emplacement du fichier réellement utilisé (utile pour les messages et la démo). */
    public static synchronized String source() {
        load();
        return source;
    }

    /**
     * Valeur d'une clé. Les anciennes clés « DataSource.* » restent acceptées
     * pour ne pas casser les fichiers déjà présents sur les postes de l'équipe.
     */
    public static String get(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null && key.startsWith("dataSource.")) {
            value = properties.getProperty("DataSource." + key.substring("dataSource.".length()));
        }
        return value;
    }

    private static String loadInto(Properties properties) {
        List<String> essais = new ArrayList<>();

        String configured = System.getProperty(CONFIG_PROPERTY);
        if (configured != null && !configured.isBlank()) {
            Path path = Path.of(configured.trim());
            if (!Files.isRegularFile(path)) {
                throw new IllegalStateException("Fichier de configuration introuvable : " + path.toAbsolutePath()
                        + "\n(option -D" + CONFIG_PROPERTY + " donnée au lancement)");
            }
            return read(path, properties);
        }

        Path dossierCourant = Path.of(System.getProperty("user.dir"), FILE_NAME);
        essais.add(dossierCourant.toAbsolutePath().toString());
        if (Files.isRegularFile(dossierCourant)) {
            return read(dossierCourant, properties);
        }

        Path aCoteDuJar = jarDirectory();
        if (aCoteDuJar != null) {
            Path fichier = aCoteDuJar.resolve(FILE_NAME);
            essais.add(fichier.toAbsolutePath().toString());
            if (Files.isRegularFile(fichier)) {
                return read(fichier, properties);
            }
        }

        essais.add("classpath:" + FILE_NAME);
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (input != null) {
                properties.load(input);
                return "classpath:" + FILE_NAME;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire " + FILE_NAME + " depuis le classpath", e);
        }

        throw new IllegalStateException(FILE_NAME + " introuvable. Emplacements essayés :\n - "
                + String.join("\n - ", essais)
                + "\nCopiez application.properties.example à côté du JAR, renommez-le "
                + FILE_NAME + " et adaptez dataSource.url, dataSource.user et dataSource.pass.");
    }

    private static String read(Path path, Properties properties) {
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
            return path.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire " + path.toAbsolutePath(), e);
        }
    }

    /** Dossier qui contient le JAR, ou null si l'application ne tourne pas depuis un JAR. */
    private static Path jarDirectory() {
        try {
            var location = AppConfig.class.getProtectionDomain().getCodeSource();
            if (location == null) {
                return null;
            }
            Path path = Path.of(location.getLocation().toURI());
            return Files.isRegularFile(path) ? path.getParent() : null;
        } catch (URISyntaxException | SecurityException | IllegalArgumentException e) {
            return null;
        }
    }

    /** Réservé aux tests : oublie la configuration chargée. */
    static synchronized void reset() {
        cache = null;
        source = null;
    }
}
