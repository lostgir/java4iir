package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.enums.StatutFacture;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.config.JdbcConnectionFactory;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.domain.Facture;
import ma.dental_ops.domain.LigneFacture;
import ma.dental_ops.repository.api.FactureDAO;
import ma.dental_ops.service.implementation.FacturationServiceImpl;
import ma.dental_ops.ui.view.FactureDocument;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public class FacturationServiceTest extends TestCase {
    @Override protected void tearDown() { Session.getInstance().deconnecter(); }

    public void test400Plus450SansRessaisie() {
        assertEquals(new BigDecimal("850.00"), FacturationServiceImpl.calculerTotal(List.of(
                new LigneFacture(1L, "Soin", 1, new BigDecimal("400.00")),
                new LigneFacture(2L, "Extraction", 1, new BigDecimal("450.00")))));
    }

    public void testQuantiteEtDecimalesExactes() {
        assertEquals(new BigDecimal("0.30"), FacturationServiceImpl.calculerTotal(
                List.of(new LigneFacture(1L, "Soin", 3, new BigDecimal("0.10")))));
        try { new LigneFacture(1L, "Soin", 0, BigDecimal.ONE); fail(); }
        catch (IllegalArgumentException expected) { }
        try { FacturationServiceImpl.calculerTotal(List.of()); fail(); }
        catch (IllegalArgumentException expected) { }
    }

    public void testMedecinNePeutPasGenererValiderOuAnnuler() {
        Session.getInstance().connecter(Utilisateur.builder()
                .statutUtilisateur(StatutUtilisateur.MEDECIN).build());
        FacturationServiceImpl service = serviceSansAccesDAO();
        refuser(() -> service.generer(1L));
        refuser(() -> service.valider(1L));
        refuser(() -> service.annuler(1L, "erreur"));
    }

    public void testAdministrateurEtSessionFermeeSansLectureFinanciere() {
        FacturationServiceImpl service = serviceSansAccesDAO();
        // Le rôle ADMINISTRATEUR a été supprimé (US-18) : un compte sans rôle n'a aucun droit
        Session.getInstance().connecter(Utilisateur.builder().build());
        refuser(service::lister);
        refuser(() -> service.consulter(1L));
        refuser(service::consultationsValidees);
        Session.getInstance().deconnecter();
        refuser(() -> service.generer(1L));
        refuser(() -> service.consulter(1L));
    }

    public void testMotifObligatoireAvantTouteConnexion() {
        Session.getInstance().connecter(Utilisateur.builder()
                .statutUtilisateur(StatutUtilisateur.SECRETAIRE).build());
        try { serviceSansAccesDAO().annuler(1L, "   "); fail(); }
        catch (IllegalArgumentException expected) { }
    }

    public void testPrevisualisationMultipageEtReimpressionStables() {
        List<LigneFacture> lignes = new ArrayList<>();
        for (int i = 0; i < 70; i++) {
            lignes.add(new LigneFacture((long) i, "Désignation complète " + "soin ".repeat(22),
                    1, new BigDecimal("10.00")));
        }
        Facture facture = new Facture(1L, "FAC-2026-00001", 1L, 1L, "Patient de test",
                LocalDate.of(2026, 12, 3), new BigDecimal("700.00"), StatutFacture.VALIDEE,
                null, null, lignes);
        FactureDocument document = new FactureDocument(facture);
        var format = FactureDocument.formatA4();
        int pages = document.nombrePages(format);
        assertTrue(pages > 1);
        BufferedImage a = new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB);
        BufferedImage b = new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB);
        var ga = a.createGraphics();
        var gb = b.createGraphics();
        try {
            for (int page = 0; page < pages; page++) {
                assertEquals(Printable.PAGE_EXISTS, document.print(ga, format, page));
                assertEquals(Printable.PAGE_EXISTS, document.print(gb, format, page));
                assertTrue(java.util.Arrays.equals(
                        a.getRGB(0, 0, 595, 842, null, 0, 595), b.getRGB(0, 0, 595, 842, null, 0, 595)));
            }
            assertEquals(Printable.NO_SUCH_PAGE, document.print(ga, format, pages));
        } finally { ga.dispose(); gb.dispose(); }
        assertEquals(new BigDecimal("700.00"), facture.total());
        assertEquals("FAC-2026-00001", facture.numero());
    }

    private FacturationServiceImpl serviceSansAccesDAO() {
        FactureDAO dao = (FactureDAO) Proxy.newProxyInstance(FactureDAO.class.getClassLoader(),
                new Class<?>[]{FactureDAO.class}, (p, m, a) -> {
                    fail("Le DAO ne doit pas être appelé pour une opération interdite.");
                    return null;
                });
        return new FacturationServiceImpl(dao, JdbcConnectionFactory.getInstance());
    }

    private void refuser(Runnable action) {
        try { action.run(); fail("L'opération aurait dû être interdite."); }
        catch (AccesRefuseException expected) { }
    }
}
