package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.config.*;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.*;
import ma.dental_ops.repository.api.*;
import ma.dental_ops.service.api.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** À exécuter uniquement dans la base jetable houda_integration_test. */
public class HoudaModulesIT extends TestCase {
    public void testModulesHoudaAvecLaConnexionPartagee() throws Exception {
        String url = AppConfig.get(AppConfig.load(), "dataSource.url");
        assertTrue("Base de test dédiée obligatoire", url != null && url.matches(".*[/]houda_integration_test(?:[?].*)?"));
        ApplicationContext c = ApplicationContext.getInstance();
        Utilisateur medecin = new Utilisateur();
        medecin.setStatutUtilisateur(StatutUtilisateur.MEDECIN);
        Session.getInstance().connecter(medecin);
        try {
            long consultationId;
            try (var cn = c.getBean(JdbcConnectionFactory.class).createConnection();
                 var ps = cn.prepareStatement("SELECT id_consultation FROM consultation ORDER BY id_consultation LIMIT 1");
                 var rs = ps.executeQuery()) {
                assertTrue("Consultation du seed requise", rs.next());
                consultationId = rs.getLong(1);
            }
            ActeService actes = c.getBean(ActeService.class);
            Acte acte = actes.ajouterActe(Acte.builder().libelle("Acte integration Houda")
                    .prix(new BigDecimal("400.00")).dureeMinutes(30).build());
            assertNotNull(acte.getId());
            assertEquals(0, new BigDecimal("400.00").compareTo(actes.rechercherActe(acte.getId()).getPrix()));
            acte.setPrix(new BigDecimal("450.00"));
            actes.modifierActe(acte);
            assertEquals(0, new BigDecimal("450.00").compareTo(actes.rechercherActe(acte.getId()).getPrix()));

            Medicament medicament = c.getBean(MedicamentRepository.class).save(Medicament.builder()
                    .nom("Medicament integration").dosage("test").forme("test").stock(10).build());
            OrdonnanceService ordonnances = c.getBean(OrdonnanceService.class);
            Ordonnance ordonnance = ordonnances.creerOrdonnance(Ordonnance.builder()
                    .consultationId(consultationId).dateOrdonnance(LocalDate.now()).instructions("Test technique").build(),
                    List.of(OrdonnanceMedicament.builder().medicamentId(medicament.getId())
                            .posologie("Test technique").duree("1 jour").quantite(1).build()));
            assertNotNull(ordonnance.getId());
            assertEquals(1, ordonnances.afficherMedicaments(ordonnance.getId()).size());
            assertEquals(Long.valueOf(consultationId), c.getBean(OrdonnanceRepository.class)
                    .findById(ordonnance.getId()).getConsultationId());

            CertificatMedicalService certificats = c.getBean(CertificatMedicalService.class);
            CertificatMedical certificat = certificats.creerCertificat(CertificatMedical.builder()
                    .consultationId(consultationId).dateCertificat(LocalDate.now())
                    .motif("Test integration").dureeRepos(1).build());
            assertEquals(Long.valueOf(consultationId), certificats.rechercherCertificat(certificat.getId()).getConsultationId());
            assertEquals("Test integration", certificats.rechercherCertificat(certificat.getId()).getMotif());
            // Plusieurs ouvertures/fermetures JDBC ne détruisent pas la connexion des autres modules.
            assertFalse(actes.afficherTousLesActes().isEmpty());
            assertFalse(certificats.afficherTousLesCertificats().isEmpty());
            assertFalse(ordonnances.afficherOrdonnances().isEmpty());
        } finally { Session.getInstance().deconnecter(); }
    }
}
