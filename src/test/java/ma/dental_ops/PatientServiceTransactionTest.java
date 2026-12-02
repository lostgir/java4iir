package ma.dental_ops;

import junit.framework.TestCase;
import ma.dental_ops.domain.DossierMedical;
import ma.dental_ops.domain.Patient;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.service.implementation.PatientServiceImpl;
import ma.dental_ops.service.shared.transaction.TransactionCallback;
import ma.dental_ops.service.shared.transaction.TransactionManager;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

/** US-02 / RG-01 : patient et dossier créés dans la même transaction. */
public class PatientServiceTransactionTest extends TestCase {

    private final Connection connexion = (Connection) Proxy.newProxyInstance(
            getClass().getClassLoader(), new Class<?>[]{Connection.class}, (p, m, a) -> null);
    private final List<Object> connexionsUtilisees = new ArrayList<>();
    private int transactions;

    /** Service de transaction factice : exécute le traitement avec une seule connexion. */
    private final TransactionManager transactionManager = new TransactionManager() {
        @Override
        public <T> T executeInTransaction(TransactionCallback<T> callback) {
            transactions++;
            try {
                return callback.execute(connexion);
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    };

    @SuppressWarnings("unchecked")
    private <T> T repository(Class<T> type, boolean echecDossier) {
        return (T) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> {
                    if (!method.getName().equals("save") || args.length != 2) {
                        throw new UnsupportedOperationException(method.getName());
                    }
                    connexionsUtilisees.add(args[1]);
                    if (args[0] instanceof Patient patient) {
                        patient.setId(12L);
                        return patient;
                    }
                    if (echecDossier) {
                        throw new IllegalStateException("Insertion du dossier refusée");
                    }
                    return (DossierMedical) args[0];
                });
    }

    public void testPatientEtDossierDansLaMemeTransaction() {
        PatientServiceImpl service = new PatientServiceImpl(
                repository(PatientRepository.class, false),
                repository(DossierMedicalRepository.class, false),
                transactionManager);

        Patient cree = service.creerPatientAvecDossier(Patient.builder().nom("Alami").build(), 2L);

        assertEquals(Long.valueOf(12L), cree.getId());
        assertEquals(1, transactions);
        assertEquals(2, connexionsUtilisees.size());
        assertSame(connexion, connexionsUtilisees.get(0));
        assertSame(connexion, connexionsUtilisees.get(1));
    }

    public void testEchecDuDossierRemonteAuServiceDeTransaction() {
        PatientServiceImpl service = new PatientServiceImpl(
                repository(PatientRepository.class, false),
                repository(DossierMedicalRepository.class, true),
                transactionManager);

        try {
            service.creerPatientAvecDossier(Patient.builder().nom("Alami").build(), 2L);
            fail("L'échec du dossier doit annuler la création");
        } catch (IllegalStateException attendue) {
            // Le TransactionManager reçoit l'erreur et fait le rollback.
            assertEquals("Insertion du dossier refusée", attendue.getMessage());
        }
    }
}
