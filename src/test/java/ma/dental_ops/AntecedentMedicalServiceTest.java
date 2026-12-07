package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.common.enums.StatutUtilisateur;
import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.AntecedentMedical;
import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.repository.api.AntecedentMedicalRepository;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.service.implementation.AntecedentMedicalServiceImpl;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** SCRUM-151 : règles du service des antécédents médicaux (US-07), sans base de données. */
public class AntecedentMedicalServiceTest extends TestCase {

    private static final long PATIENT_AVEC_DOSSIER = 1L;
    private static final long PATIENT_SANS_DOSSIER = 2L;
    private static final long DOSSIER = 10L;

    private FakeAntecedentRepository antecedents;
    private AntecedentMedicalServiceImpl service;

    @Override
    protected void setUp() {
        antecedents = new FakeAntecedentRepository();
        service = new AntecedentMedicalServiceImpl(antecedents, new FakeDossierRepository());
        connecter(StatutUtilisateur.MEDECIN);
    }

    @Override
    protected void tearDown() {
        Session.getInstance().deconnecter();
    }

    public void testAjoutRattacheAuDossierDuPatient() {
        AntecedentMedical cree = service.ajouter(PATIENT_AVEC_DOSSIER, antecedent("  Diabète  "));

        assertNotNull(cree.getId());
        assertEquals(Long.valueOf(DOSSIER), cree.getDossierId());
        assertEquals("Diabète", cree.getDescription());
        assertEquals(1, service.consulterParPatient(PATIENT_AVEC_DOSSIER).size());
    }

    public void testAjoutRefuseSansDossierMedical() {
        try {
            service.ajouter(PATIENT_SANS_DOSSIER, antecedent("Asthme"));
            fail("Un patient sans dossier ne peut pas recevoir d'antécédent.");
        } catch (IllegalArgumentException expected) {
            assertTrue(antecedents.donnees.isEmpty());
        }
    }

    public void testDescriptionEtTypeObligatoires() {
        AntecedentMedical sansDescription = antecedent("   ");
        AntecedentMedical sansType = antecedent("Hypertension");
        sansType.setTypeAntecedent(null);

        for (AntecedentMedical invalide : List.of(sansDescription, sansType)) {
            try {
                service.ajouter(PATIENT_AVEC_DOSSIER, invalide);
                fail("Saisie incomplète acceptée.");
            } catch (IllegalArgumentException expected) {
                // attendu
            }
        }
        assertTrue(antecedents.donnees.isEmpty());
    }

    public void testDateDeDebutDansLeFuturRefusee() {
        AntecedentMedical a = antecedent("Allergie pénicilline");
        a.setDateDebut(LocalDate.now().plusDays(1));
        try {
            service.ajouter(PATIENT_AVEC_DOSSIER, a);
            fail("Date future acceptée.");
        } catch (IllegalArgumentException expected) {
            assertTrue(antecedents.donnees.isEmpty());
        }
    }

    public void testPatientSansDossierRendUneListeVide() {
        assertTrue(service.consulterParPatient(PATIENT_SANS_DOSSIER).isEmpty());
    }

    public void testModificationGardeLeDossierDOrigine() {
        AntecedentMedical cree = service.ajouter(PATIENT_AVEC_DOSSIER, antecedent("Diabète"));

        AntecedentMedical modif = antecedent("Diabète de type 2");
        modif.setId(cree.getId());
        modif.setDossierId(999L);
        service.modifier(modif);

        AntecedentMedical relu = service.consulterParId(cree.getId());
        assertEquals("Diabète de type 2", relu.getDescription());
        assertEquals(Long.valueOf(DOSSIER), relu.getDossierId());
    }

    public void testModificationDUnAntecedentInexistantRefusee() {
        AntecedentMedical fantome = antecedent("Inconnu");
        fantome.setId(404L);
        try {
            service.modifier(fantome);
            fail("Modification d'un antécédent inexistant acceptée.");
        } catch (IllegalArgumentException expected) {
            // attendu
        }
    }

    public void testSuppression() {
        AntecedentMedical cree = service.ajouter(PATIENT_AVEC_DOSSIER, antecedent("Diabète"));
        service.supprimer(cree.getId());
        assertTrue(service.consulterParPatient(PATIENT_AVEC_DOSSIER).isEmpty());
    }

    public void testSecretaireNAPasAccesAuxAntecedents() {
        connecter(StatutUtilisateur.SECRETAIRE);
        try {
            service.consulterParPatient(PATIENT_AVEC_DOSSIER);
            fail("La secrétaire ne doit pas voir le dossier médical.");
        } catch (AccesRefuseException expected) {
            // attendu
        }
        try {
            service.ajouter(PATIENT_AVEC_DOSSIER, antecedent("Diabète"));
            fail("La secrétaire ne doit pas modifier le dossier médical.");
        } catch (AccesRefuseException expected) {
            assertTrue(antecedents.donnees.isEmpty());
        }
    }

    // ----- outils -----

    private static AntecedentMedical antecedent(String description) {
        return AntecedentMedical.builder()
                .typeAntecedent("Médical")
                .description(description)
                .dateDebut(LocalDate.of(2020, 1, 15))
                .build();
    }

    private static void connecter(StatutUtilisateur role) {
        Session.getInstance().connecter(Utilisateur.builder()
                .idUtilisateur(1L)
                .login("test")
                .statutUtilisateur(role)
                .actif(true)
                .build());
    }

    private static final class FakeDossierRepository implements DossierMedicalRepository {
        @Override
        public DossierMedical save(DossierMedical dossier) {
            return dossier;
        }

        @Override
        public DossierMedical findByPatientId(Long patientId) {
            if (patientId != null && patientId == PATIENT_AVEC_DOSSIER) {
                DossierMedical d = new DossierMedical();
                d.setId(DOSSIER);
                d.setPatientId(patientId);
                return d;
            }
            return null;
        }

        @Override
        public DossierMedical save(DossierMedical dossier, Connection connection) {
            return dossier;
        }
    }

    private static final class FakeAntecedentRepository implements AntecedentMedicalRepository {
        private final Map<Long, AntecedentMedical> donnees = new LinkedHashMap<>();
        private long sequence = 1;

        @Override
        public AntecedentMedical save(AntecedentMedical antecedent) {
            antecedent.setId(sequence++);
            donnees.put(antecedent.getId(), antecedent);
            return antecedent;
        }

        @Override
        public AntecedentMedical save(AntecedentMedical antecedent, Connection connection) {
            return save(antecedent);
        }

        @Override
        public List<AntecedentMedical> findByDossierId(Long dossierId) {
            List<AntecedentMedical> resultat = new ArrayList<>();
            for (AntecedentMedical a : donnees.values()) {
                if (dossierId.equals(a.getDossierId())) {
                    resultat.add(a);
                }
            }
            return resultat;
        }

        @Override
        public AntecedentMedical findById(Long id) {
            return donnees.get(id);
        }

        @Override
        public AntecedentMedical update(AntecedentMedical antecedent) {
            donnees.put(antecedent.getId(), antecedent);
            return antecedent;
        }

        @Override
        public void deleteById(Long id) {
            donnees.remove(id);
        }
    }
}
