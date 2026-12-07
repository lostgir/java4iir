package ma.dental_ops.config;

import junit.framework.TestCase;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfigTest extends TestCase {

    @Override
    protected void setUp() {
        System.clearProperty(AppConfig.CONFIG_PROPERTY);
        AppConfig.reset();
    }

    @Override
    protected void tearDown() {
        System.clearProperty(AppConfig.CONFIG_PROPERTY);
        AppConfig.reset();
    }

    public void testFichierDonneAuLancementPrioritaire() throws Exception {
        Path fichier = Files.createTempFile("dentalsoft", ".properties");
        Files.writeString(fichier, "dataSource.url=jdbc:mysql://externe:3306/db\n");
        System.setProperty(AppConfig.CONFIG_PROPERTY, fichier.toString());

        Properties properties = AppConfig.load();

        assertEquals("jdbc:mysql://externe:3306/db", AppConfig.get(properties, "dataSource.url"));
        assertEquals(fichier.toAbsolutePath().toString(), AppConfig.source());
    }

    public void testFichierDonneAuLancementIntrouvable() {
        System.setProperty(AppConfig.CONFIG_PROPERTY, "/nexiste/pas/application.properties");
        try {
            AppConfig.load();
            fail("Un chemin de configuration invalide doit etre signale");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("introuvable"));
        }
    }

    public void testAnciennesClesDataSourceAcceptees() {
        Properties properties = new Properties();
        properties.setProperty("DataSource.url", "jdbc:mysql://ancien");

        assertEquals("jdbc:mysql://ancien", AppConfig.get(properties, "dataSource.url"));
        assertNull(AppConfig.get(properties, "repository.patient"));
    }

    public void testNouvelleCleGagneSurAncienne() {
        Properties properties = new Properties();
        properties.setProperty("DataSource.url", "ancien");
        properties.setProperty("dataSource.url", "nouveau");

        assertEquals("nouveau", AppConfig.get(properties, "dataSource.url"));
    }

    public void testRepliSurLeClasspath() {
        // Sans option ni fichier dans le dossier courant, src/test/resources est utilise.
        if (Files.isRegularFile(Path.of(System.getProperty("user.dir"), AppConfig.FILE_NAME))) {
            return; // un fichier local au dossier courant est prioritaire : cas non testable ici
        }
        assertEquals("classpath:application.properties", AppConfig.source());
    }
}
