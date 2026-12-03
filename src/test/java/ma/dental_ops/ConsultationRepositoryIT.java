package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Consultation;
import ma.dental_ops.common.enums.StatutConsultation;
import ma.dental_ops.repository.jdbcMySql.ConsultationRepositoryImpl;
import java.time.LocalDate;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Exécuter exclusivement dans une base jetable nommée consultation_us08_test. */
public class ConsultationRepositoryIT extends TestCase {
    private final JdbcConnectionFactory factory = JdbcConnectionFactory.getInstance();
    private final ConsultationRepositoryImpl repository = new ConsultationRepositoryImpl(factory);

    @Override protected void setUp() throws Exception {
        try (var cn = factory.createConnection(); var s = cn.createStatement()) {
            if (!"consultation_us08_test".equals(cn.getCatalog())) {
                throw new IllegalStateException("Test réservé à consultation_us08_test.");
            }
            s.executeUpdate("DROP TABLE IF EXISTS consultation");
            s.executeUpdate("DROP TABLE IF EXISTS dossier_medical");
            s.executeUpdate("DROP TABLE IF EXISTS rendez_vous");
            s.executeUpdate("CREATE TABLE rendez_vous (id_rendez_vous BIGINT PRIMARY KEY, patient_id BIGINT NOT NULL)");
            s.executeUpdate("CREATE TABLE dossier_medical (id_dossier BIGINT PRIMARY KEY, patient_id BIGINT NOT NULL UNIQUE)");
            s.executeUpdate("""
                    CREATE TABLE consultation (
                    id_consultation BIGINT AUTO_INCREMENT PRIMARY KEY,
                    rendez_vous_id BIGINT NOT NULL UNIQUE, date_consultation DATE NOT NULL,
                    observations TEXT, statut ENUM('EN_COURS','VALIDEE') NOT NULL DEFAULT 'EN_COURS',
                    FOREIGN KEY (rendez_vous_id) REFERENCES rendez_vous(id_rendez_vous))
                    """);
            s.executeUpdate("INSERT INTO dossier_medical VALUES (10,1),(20,2)");
            s.executeUpdate("INSERT INTO rendez_vous VALUES (100,1),(101,1),(200,2)");
        }
    }

    public void testObservationLieeAuBonDossierEtConsultation() {
        Consultation a = repository.creer(10L, 100L, LocalDate.now());
        Consultation b = repository.creer(10L, 101L, LocalDate.now());
        assertTrue(repository.enregistrerObservation(10L, a.getIdConsultation(), "confidentiel"));
        assertEquals("confidentiel", repository.trouver(10L, a.getIdConsultation()).getObservations());
        assertEquals("", repository.trouver(10L, b.getIdConsultation()).getObservations());
        assertNull(repository.trouver(20L, a.getIdConsultation()));
        assertFalse(repository.enregistrerObservation(20L, a.getIdConsultation(), "mauvais dossier"));
        assertFalse(repository.valider(20L, a.getIdConsultation()));
    }

    public void testCreationRefuseRdvDunAutrePatient() {
        try { repository.creer(10L, 200L, LocalDate.now()); fail(); }
        catch (IllegalArgumentException expected) { assertTrue(repository.lister(10L).isEmpty()); }
    }

    public void testClotureVerrouilleObservation() {
        Consultation c = repository.creer(10L, 100L, LocalDate.now());
        assertTrue(repository.enregistrerObservation(10L, c.getIdConsultation(), "avant"));
        assertTrue(repository.valider(10L, c.getIdConsultation()));
        assertFalse(repository.enregistrerObservation(10L, c.getIdConsultation(), "après"));
        assertFalse(repository.valider(10L, c.getIdConsultation()));
        assertEquals(StatutConsultation.VALIDEE, repository.trouver(10L, c.getIdConsultation()).getStatut());
        assertEquals("avant", repository.trouver(10L, c.getIdConsultation()).getObservations());
    }

    public void testUnRdvUniqueMemeEnCreationConcurrente() throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            var depart = new CountDownLatch(1);
            java.util.concurrent.Callable<Boolean> creer = () -> {
                depart.await();
                try { repository.creer(10L, 100L, LocalDate.now()); return true; }
                catch (IllegalStateException expected) {
                    assertTrue(expected.getMessage().contains("déjà une consultation"));
                    return false;
                }
            };
            var a = pool.submit(creer);
            var b = pool.submit(creer);
            depart.countDown();
            assertTrue(a.get(10, TimeUnit.SECONDS) ^ b.get(10, TimeUnit.SECONDS));
            assertEquals(1, repository.lister(10L).size());
        }
    }
}
