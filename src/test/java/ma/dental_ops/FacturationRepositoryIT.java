package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.enums.StatutFacture;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Facture;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.repository.jdbcMySql.FactureDAOImpl;
import ma.dental_ops.service.implementation.FacturationServiceImpl;
import ma.dental_ops.ui.view.FactureDocument;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Exige le schéma complet V6 dans une base jetable appelée facturation_test. */
public class FacturationRepositoryIT extends TestCase {
    private final JdbcConnectionFactory factory = JdbcConnectionFactory.getInstance();
    private final FacturationServiceImpl service = new FacturationServiceImpl(new FactureDAOImpl(), factory);

    @Override protected void setUp() throws Exception {
        try (var cn = factory.createConnection(); var s = cn.createStatement()) {
            if (!"facturation_test".equals(cn.getCatalog())) throw new IllegalStateException("Base jetable obligatoire.");
            s.execute("SET FOREIGN_KEY_CHECKS=0");
            for (String table : new String[]{"paiement", "detail_facture", "facture", "facture_sequence",
                    "consultation_acte", "consultation", "rendez_vous", "acte", "patient"}) {
                s.executeUpdate("TRUNCATE TABLE " + table);
            }
            s.execute("SET FOREIGN_KEY_CHECKS=1");
            s.executeUpdate("INSERT INTO patient (id_patient, nom, prenom) VALUES (1,'Alami','Sara'),(2,'Tazi','Ali')");
            s.executeUpdate("INSERT INTO acte (id_acte,libelle,prix) VALUES (1,'Soin',1000),(2,'Extraction',2000)");
            for (int i = 1; i <= 20; i++) {
                s.executeUpdate("INSERT INTO rendez_vous (id_rendez_vous,patient_id,date_rendez_vous,heure_rendez_vous)"
                        + " VALUES (" + i + "," + (i % 2 + 1) + ",CURRENT_DATE,'09:00')");
                s.executeUpdate("INSERT INTO consultation (id_consultation,rendez_vous_id,date_consultation,statut)"
                        + " VALUES (" + i + "," + i + ",CURRENT_DATE,'" + (i == 3 ? "EN_COURS" : "VALIDEE") + "')");
                if (i != 20) {
                    s.executeUpdate("INSERT INTO consultation_acte (consultation_id,acte_id,quantite,prix_applique)"
                            + " VALUES (" + i + ",1,1,400),(" + i + ",2,1,450)");
                }
            }
        }
        connecter(StatutUtilisateur.SECRETAIRE);
    }

    @Override protected void tearDown() { Session.getInstance().deconnecter(); }

    public void testTotal850EtInstantaneApresModificationCatalogueEtInterventions() throws Exception {
        Facture facture = service.generer(1L);
        assertEquals(new BigDecimal("850.00"), facture.total());
        assertTrue(facture.numero().matches("FAC-[0-9]{4}-[0-9]{5}"));
        assertEquals(2, facture.lignes().size());
        facture = service.valider(facture.id());
        sql("UPDATE acte SET prix=9000, libelle=CONCAT(libelle,' nouveau')");
        sql("UPDATE consultation_acte SET prix_applique=8000 WHERE consultation_id=1");
        Facture relue = service.consulter(facture.id());
        assertEquals(StatutFacture.VALIDEE, relue.statut());
        assertEquals(new BigDecimal("850.00"), relue.total());
        assertEquals(new BigDecimal("400.00"), relue.lignes().get(0).prixUnitaire());
        assertEquals("Soin", relue.lignes().get(0).designation());
        refuserSQL("UPDATE facture SET montant_total=999 WHERE id_facture=" + facture.id());
        refuserSQL("UPDATE detail_facture SET prix_unitaire=999 WHERE facture_id=" + facture.id());
        refuserSQL("DELETE FROM detail_facture WHERE facture_id=" + facture.id());
    }

    public void testGenerationRepeteeEtImpressionSansNouvelleFacture() throws Exception {
        Facture a = service.generer(1L);
        Facture b = service.generer(1L);
        assertEquals(a.id(), b.id());
        assertEquals(a.numero(), b.numero());
        var doc = new FactureDocument(service.consulter(a.id()));
        var image = new java.awt.image.BufferedImage(595, 842, java.awt.image.BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        try {
            doc.print(g, FactureDocument.formatA4(), 0);
            doc.print(g, FactureDocument.formatA4(), 0);
        } finally { g.dispose(); }
        assertEquals(1, service.lister().size());
        assertEquals(1, scalaire("SELECT dernier_numero FROM facture_sequence"));
    }

    public void testRefusConsultationNonValideeOuSansInterventions() throws Exception {
        try { service.generer(3L); fail(); } catch (IllegalStateException expected) { }
        try { service.generer(20L); fail(); } catch (IllegalArgumentException expected) { }
        assertEquals(0, service.lister().size());
        assertEquals(0, scalaire("SELECT COUNT(*) FROM facture_sequence"));
    }

    public void testAnnulationAvecMotifEtRefusDePaiementApresAnnulation() throws Exception {
        Facture f = service.valider(service.generer(1L).id());
        f = service.annuler(f.id(), "Erreur de facturation");
        assertEquals(StatutFacture.ANNULEE, f.statut());
        assertEquals("Erreur de facturation", f.motifAnnulation());
        assertEquals(f.id(), service.generer(1L).id());
        refuserSQL(paiement(f.id()));
        try { service.valider(f.id()); fail(); } catch (IllegalStateException expected) { }
    }

    public void testAnnulationRefuseeAvecPaiementPartiel() throws Exception {
        Facture f = service.valider(service.generer(1L).id());
        sql(paiement(f.id()));
        try { service.annuler(f.id(), "Erreur"); fail(); }
        catch (IllegalStateException expected) { }
        assertEquals(StatutFacture.VALIDEE, service.consulter(f.id()).statut());
    }

    public void testMedecinLectureSeuleEtAucuneObservationExposee() {
        Facture f = service.generer(1L);
        connecter(StatutUtilisateur.MEDECIN);
        assertEquals(f.numero(), service.consulter(f.id()).numero());
        assertEquals(1, service.lister().size());
        assertEquals(19, service.consultationsValidees().size());
        try { service.generer(2L); fail(); } catch (SecurityException expected) { }
        try { service.valider(f.id()); fail(); } catch (SecurityException expected) { }
        try { service.annuler(f.id(), "x"); fail(); } catch (SecurityException expected) { }
    }

    public void testUniciteConcurrenteMemeConsultation() throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            var depart = new CountDownLatch(1);
            java.util.concurrent.Callable<Facture> action = () -> { depart.await(); return service.generer(1L); };
            var a = pool.submit(action);
            var b = pool.submit(action);
            depart.countDown();
            Facture fa = a.get(30, TimeUnit.SECONDS);
            Facture fb = b.get(30, TimeUnit.SECONDS);
            assertEquals(fa.id(), fb.id());
            assertEquals(fa.numero(), fb.numero());
            assertEquals(1, service.lister().size());
            assertEquals(1, scalaire("SELECT dernier_numero FROM facture_sequence"));
        }
    }

    public void testNumerosConcurrentsDistinctsEtContigus() throws Exception {
        try (var pool = Executors.newFixedThreadPool(4)) {
            var depart = new CountDownLatch(1);
            var futures = new ArrayList<java.util.concurrent.Future<Facture>>();
            for (long id : new long[]{1,2,4,5}) {
                futures.add(pool.submit(() -> { depart.await(); return service.generer(id); }));
            }
            depart.countDown();
            var numeros = new java.util.HashSet<String>();
            for (var f : futures) numeros.add(f.get(30, TimeUnit.SECONDS).numero());
            assertEquals(4, numeros.size());
            String annee = Integer.toString(java.time.LocalDate.now().getYear());
            for (int i = 1; i <= 4; i++) {
                assertTrue(numeros.contains(String.format(java.util.Locale.ROOT, "FAC-%s-%05d", annee, i)));
            }
        }
    }

    public void testEchecInsertionAnnuleAussiLaSequence() throws Exception {
        sql("CREATE TRIGGER facture_test_echec BEFORE INSERT ON detail_facture FOR EACH ROW"
                + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Test rollback'");
        try {
            try { service.generer(1L); fail(); } catch (IllegalStateException expected) { }
            assertEquals(0, service.lister().size());
            assertEquals(0, scalaire("SELECT COUNT(*) FROM facture_sequence"));
        } finally { sql("DROP TRIGGER facture_test_echec"); }
        assertTrue(service.generer(1L).numero().endsWith("-00001"));
    }

    public void testPaiementEtAnnulationConcurrentsRestentCoherents() throws Exception {
        Facture facture = service.valider(service.generer(1L).id());
        try (var pool = Executors.newFixedThreadPool(2)) {
            var depart = new CountDownLatch(1);
            var annulation = pool.submit(() -> {
                depart.await();
                try { service.annuler(facture.id(), "Erreur"); return true; }
                catch (IllegalStateException expected) { return false; }
            });
            var encaissement = pool.submit(() -> {
                depart.await();
                try { sql(paiement(facture.id())); return true; }
                catch (SQLException expected) { return false; }
            });
            depart.countDown();
            boolean annulee = annulation.get(30, TimeUnit.SECONDS);
            boolean payee = encaissement.get(30, TimeUnit.SECONDS);
            assertTrue(annulee ^ payee);
            assertFalse(service.consulter(facture.id()).statut() == StatutFacture.ANNULEE
                    && scalaire("SELECT COUNT(*) FROM paiement WHERE statut='PAYE'") > 0);
        }
    }

    private String paiement(Long factureId) {
        return "INSERT INTO paiement (facture_id,montant,date_paiement,mode_paiement,statut) VALUES ("
                + factureId + ",100,CURRENT_DATE,'ESPECES','PAYE')";
    }

    private void sql(String sql) throws SQLException {
        try (var cn = factory.createConnection(); var s = cn.createStatement()) { s.execute(sql); }
    }

    private int scalaire(String sql) throws SQLException {
        try (var cn = factory.createConnection(); var s = cn.createStatement(); var rs = s.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void refuserSQL(String requete) throws SQLException {
        try { sql(requete); fail("La base doit refuser la modification."); }
        catch (SQLException expected) { assertEquals("45000", expected.getSQLState()); }
    }

    private void connecter(StatutUtilisateur role) {
        Session.getInstance().connecter(Utilisateur.builder().statutUtilisateur(role).build());
    }
}
