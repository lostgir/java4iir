package ma.dental_ops.service;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.CertificatMedical;
import ma.dental_ops.repository.api.CertificatMedicalRepository;
import ma.dental_ops.service.implementation.CertificatMedicalServiceImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static ma.dental_ops.service.ActeServiceTest.assertInvalide;
import static ma.dental_ops.service.ActeServiceTest.assertRefuse;
import static ma.dental_ops.service.ActeServiceTest.connecter;

/** US-11 / SCRUM-150 : règles de validation et droits du service des certificats. Aucun accès MySQL. */
public class CertificatMedicalServiceTest extends TestCase {

    private FakeCertificatRepository repository;
    private CertificatMedicalServiceImpl service;

    @Override
    protected void setUp() {
        repository = new FakeCertificatRepository();
        service = new CertificatMedicalServiceImpl(repository);
        connecter(StatutUtilisateur.MEDECIN);
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    public void testCertificatValideEnregistre() {
        CertificatMedical cree = service.creerCertificat(certificat(10L, "Extraction dentaire", 3));

        assertNotNull(cree.getId());
        assertSame(cree, service.rechercherCertificat(cree.getId()));
    }

    public void testCertificatNullRefuse() {
        assertInvalide(() -> service.creerCertificat(null), "Certificat obligatoire");
    }

    public void testConsultationObligatoire() {
        assertInvalide(() -> service.creerCertificat(certificat(null, "Soin", 1)), "ID consultation obligatoire");
    }

    public void testDateObligatoire() {
        CertificatMedical sansDate = certificat(10L, "Soin", 1);
        sansDate.setDateCertificat(null);

        assertInvalide(() -> service.creerCertificat(sansDate), "Date obligatoire");
    }

    public void testMotifObligatoire() {
        assertInvalide(() -> service.creerCertificat(certificat(10L, " ", 1)), "Motif obligatoire");
        assertInvalide(() -> service.creerCertificat(certificat(10L, null, 1)), "Motif obligatoire");
    }

    public void testDureeReposNegativeRefusee() {
        assertInvalide(() -> service.creerCertificat(certificat(10L, "Soin", -1)), "Durée de repos invalide");
        assertTrue(repository.findAll().isEmpty());
    }

    public void testDureeReposZeroOuAbsenteAcceptee() {
        assertNotNull(service.creerCertificat(certificat(10L, "Contrôle", 0)).getId());
        assertNotNull(service.creerCertificat(certificat(10L, "Contrôle", null)).getId());
    }

    public void testRechercheEtSuppressionSansIdRefusees() {
        assertInvalide(() -> service.rechercherCertificat(null), "ID obligatoire");
        assertInvalide(() -> service.supprimerCertificat(null), "ID obligatoire");
    }

    public void testSecretaireNeGerePasLesCertificats() {
        connecter(StatutUtilisateur.SECRETAIRE);

        assertRefuse(() -> service.creerCertificat(certificat(10L, "Soin", 1)));
        assertRefuse(() -> service.rechercherCertificat(1L));
        assertRefuse(() -> service.supprimerCertificat(1L));
        assertTrue(repository.findAll().isEmpty());
    }

    // ----- outils -----

    private static CertificatMedical certificat(Long consultationId, String motif, Integer dureeRepos) {
        return CertificatMedical.builder().consultationId(consultationId).dateCertificat(LocalDate.of(2026, 12, 7))
                .motif(motif).dureeRepos(dureeRepos).build();
    }

    private static class FakeCertificatRepository implements CertificatMedicalRepository {
        private final Map<Long, CertificatMedical> donnees = new LinkedHashMap<>();
        private long prochainId = 1;

        @Override
        public CertificatMedical save(CertificatMedical c) {
            c.setId(prochainId++);
            donnees.put(c.getId(), c);
            return c;
        }

        @Override
        public CertificatMedical findById(Long id) {
            return donnees.get(id);
        }

        @Override
        public List<CertificatMedical> findAll() {
            return new ArrayList<>(donnees.values());
        }

        @Override
        public void deleteById(Long id) {
            donnees.remove(id);
        }
    }
}
