package ma.dental_ops.config;

import ma.dental_ops.repository.api.CabinetRepository;
import ma.dental_ops.repository.api.ChargeRepository;
import ma.dental_ops.repository.api.FactureDAO;
import ma.dental_ops.service.api.FacturationService;
import ma.dental_ops.repository.api.ConsultationRepository;
import ma.dental_ops.repository.api.DossierMedicalRepository;
import ma.dental_ops.repository.api.FactureRepository;
import ma.dental_ops.repository.api.FileAttenteRepository;
import ma.dental_ops.repository.api.PatientRepository;
import ma.dental_ops.repository.api.RendezVousRepository;
import ma.dental_ops.repository.api.UtilisateurRepository;
import ma.dental_ops.service.api.AuthService;
import ma.dental_ops.service.api.CabinetService;
import ma.dental_ops.service.api.CaisseService;
import ma.dental_ops.service.api.ConsultationService;
import ma.dental_ops.service.api.GestionComptesService;
import ma.dental_ops.service.api.UtilisateurFormValidator;
import ma.dental_ops.service.api.ChargeService;
import ma.dental_ops.service.api.DashboardService;
import ma.dental_ops.service.api.FileAttenteService;
import ma.dental_ops.service.api.LoginFormValidator;
import ma.dental_ops.service.api.PasswordEncoder;
import ma.dental_ops.service.api.PatientService;
import ma.dental_ops.service.api.RendezVousService;
import ma.dental_ops.service.api.UtilisateurService;
import ma.dental_ops.service.shared.transaction.JdbcTransactionManager;
import ma.dental_ops.service.shared.transaction.TransactionManager;
import ma.dental_ops.ui.controller.DashboardController;
import ma.dental_ops.ui.controller.GestionComptesController;
import ma.dental_ops.ui.controller.LoginController;
import ma.dental_ops.ui.controller.PatientController;
import ma.dental_ops.ui.controller.UtilisateurController;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Contexte IoC minimal de DentalSoft.
 *
 * <p>Les classes concretes proviennent de application.properties (lu en dehors
 * du JAR, voir {@link AppConfig}). Le contexte cree par Reflection les
 * repositories, les services et les controleurs, et injecte leurs dependances
 * par constructeur.</p>
 */
public final class ApplicationContext {

    /**
     * Implémentations utilisées quand une clé est absente de application.properties :
     * les fichiers déjà présents sur les postes de l'équipe continuent de fonctionner.
     */
    private static final Map<String, String> DEFAULTS = Map.ofEntries(
            Map.entry("repository.facture", "ma.dental_ops.repository.jdbcMySql.FactureDAOImpl"),
            Map.entry("service.facturation", "ma.dental_ops.service.implementation.FacturationServiceImpl"),
            Map.entry("service.passwordEncoder", "ma.dental_ops.service.implementation.BCryptPasswordEncoder"),
            Map.entry("service.loginFormValidator", "ma.dental_ops.service.implementation.LoginFormValidatorImpl"),
            Map.entry("service.rendezVous", "ma.dental_ops.service.implementation.RendezVousServiceImpl"),
            // Caisse : clé distincte de repository.facture (FactureDAO de la facturation)
            Map.entry("repository.caisse", "ma.dental_ops.repository.jdbcMySql.FactureRepositoryImpl"),
            Map.entry("service.caisse", "ma.dental_ops.service.implementation.CaisseServiceImpl"),
            Map.entry("controller.login", "ma.dental_ops.ui.controller.LoginController"),
            Map.entry("controller.patient", "ma.dental_ops.ui.controller.PatientController"),
            Map.entry("controller.utilisateur", "ma.dental_ops.ui.controller.UtilisateurController"),
            Map.entry("controller.dashboard", "ma.dental_ops.ui.controller.DashboardController"));

    private static final ApplicationContext INSTANCE = new ApplicationContext();

    private final Map<Class<?>, Object> beans = new HashMap<>();
    private final Properties properties;

    private ApplicationContext() {
        properties = AppConfig.load();
        initializeBeans();
    }

    public static ApplicationContext getInstance() {
        return INSTANCE;
    }

    public <T> T getBean(Class<T> contract) {
        Object bean = beans.get(contract);
        if (bean == null) {
            throw new IllegalArgumentException("Aucun composant configure pour " + contract.getName());
        }
        return contract.cast(bean);
    }

    private void initializeBeans() {
        JdbcConnectionFactory connectionFactory = JdbcConnectionFactory.getInstance();
        register(JdbcConnectionFactory.class, connectionFactory);

        UtilisateurRepository utilisateurRepository = create(
                "repository.utilisateur", UtilisateurRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        PatientRepository patientRepository = create(
                "repository.patient", PatientRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        DossierMedicalRepository dossierRepository = create(
                "repository.dossierMedical", DossierMedicalRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        FileAttenteRepository fileAttenteRepository = create(
                "repository.fileAttente", FileAttenteRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        RendezVousRepository rendezVousRepository = create(
                "repository.rendezVous", RendezVousRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        ConsultationRepository consultationRepository = create(
                "repository.consultation", ConsultationRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        ChargeRepository chargeRepository = create(
                "repository.charge", ChargeRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);

        register(UtilisateurRepository.class, utilisateurRepository);
        register(PatientRepository.class, patientRepository);
        register(DossierMedicalRepository.class, dossierRepository);
        register(FileAttenteRepository.class, fileAttenteRepository);
        register(RendezVousRepository.class, rendezVousRepository);
        register(ConsultationRepository.class, consultationRepository);
        register(ChargeRepository.class, chargeRepository);
        FactureDAO factureDAO = create("repository.facture", FactureDAO.class,
                new Class<?>[]{});
        register(FactureDAO.class, factureDAO);
        register(FacturationService.class, create("service.facturation", FacturationService.class,
                new Class<?>[]{FactureDAO.class, JdbcConnectionFactory.class}, factureDAO, connectionFactory));

        PasswordEncoder passwordEncoder = create(
                "service.passwordEncoder", PasswordEncoder.class, new Class<?>[]{});
        LoginFormValidator loginFormValidator = create(
                "service.loginFormValidator", LoginFormValidator.class, new Class<?>[]{});
        register(PasswordEncoder.class, passwordEncoder);
        register(LoginFormValidator.class, loginFormValidator);

        register(AuthService.class, create(
                "service.auth", AuthService.class,
                new Class<?>[]{UtilisateurRepository.class, PasswordEncoder.class, LoginFormValidator.class},
                utilisateurRepository, passwordEncoder, loginFormValidator));
        register(UtilisateurService.class, create(
                "service.utilisateur", UtilisateurService.class,
                new Class<?>[]{UtilisateurRepository.class}, utilisateurRepository));
        // Service de transaction partagé (optionnel dans application.properties :
        // JdbcTransactionManager par défaut).
        TransactionManager transactionManager = properties.getProperty("service.transactionManager") == null
                ? new JdbcTransactionManager(connectionFactory)
                : create("service.transactionManager", TransactionManager.class,
                        new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        register(TransactionManager.class, transactionManager);

        register(PatientService.class, create(
                "service.patient", PatientService.class,
                new Class<?>[]{PatientRepository.class, DossierMedicalRepository.class, TransactionManager.class},
                patientRepository, dossierRepository, transactionManager));

        // ----- US-18 : gestion des comptes et parametres du cabinet -----
        // Cles optionnelles : sans elles, les implementations par defaut sont utilisees.
        CabinetRepository cabinetRepository = createOuDefaut(
                "repository.cabinet", CabinetRepository.class,
                "ma.dental_ops.repository.jdbcMySql.CabinetRepositoryImpl",
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        register(CabinetRepository.class, cabinetRepository);
        UtilisateurFormValidator utilisateurFormValidator = createOuDefaut(
                "service.utilisateurFormValidator", UtilisateurFormValidator.class,
                "ma.dental_ops.service.implementation.UtilisateurFormValidatorImpl", new Class<?>[]{});
        register(UtilisateurFormValidator.class, utilisateurFormValidator);
        register(GestionComptesService.class, createOuDefaut(
                "service.gestionComptes", GestionComptesService.class,
                "ma.dental_ops.service.implementation.GestionComptesServiceImpl",
                new Class<?>[]{UtilisateurRepository.class, PasswordEncoder.class,
                        UtilisateurFormValidator.class, TransactionManager.class},
                utilisateurRepository, passwordEncoder, utilisateurFormValidator, transactionManager));
        register(CabinetService.class, createOuDefaut(
                "service.cabinet", CabinetService.class,
                "ma.dental_ops.service.implementation.CabinetServiceImpl",
                new Class<?>[]{CabinetRepository.class}, cabinetRepository));
        register(FileAttenteService.class, create(
                "service.fileAttente", FileAttenteService.class,
                new Class<?>[]{FileAttenteRepository.class}, fileAttenteRepository));
        register(DashboardService.class, create(
                "service.dashboard", DashboardService.class,
                new Class<?>[]{RendezVousRepository.class, ConsultationRepository.class},
                rendezVousRepository, consultationRepository));
        register(ChargeService.class, create(
                "service.charge", ChargeService.class,
                new Class<?>[]{ChargeRepository.class}, chargeRepository));
        register(ConsultationService.class, createOuDefaut(
                "service.consultation", ConsultationService.class,
                "ma.dental_ops.service.implementation.ConsultationServiceImpl",
                new Class<?>[]{ConsultationRepository.class}, consultationRepository));

        // ----- Agenda (US-05) et caisse (BF-31) : clés facultatives -----
        register(RendezVousService.class, create(
                "service.rendezVous", RendezVousService.class,
                new Class<?>[]{RendezVousRepository.class, PatientRepository.class},
                rendezVousRepository, patientRepository));
        FactureRepository caisseRepository = create(
                "repository.caisse", FactureRepository.class,
                new Class<?>[]{JdbcConnectionFactory.class}, connectionFactory);
        register(FactureRepository.class, caisseRepository);
        register(CaisseService.class, create(
                "service.caisse", CaisseService.class,
                new Class<?>[]{FactureRepository.class, PatientRepository.class},
                caisseRepository, patientRepository));

        // Controleurs (ChargeController depend de l'utilisateur connecte : il est cree par MainView).
        register(LoginController.class, create(
                "controller.login", LoginController.class,
                new Class<?>[]{AuthService.class, LoginFormValidator.class},
                getBean(AuthService.class), loginFormValidator));
        register(PatientController.class, create(
                "controller.patient", PatientController.class,
                new Class<?>[]{PatientService.class}, getBean(PatientService.class)));
        register(UtilisateurController.class, create(
                "controller.utilisateur", UtilisateurController.class,
                new Class<?>[]{UtilisateurService.class}, getBean(UtilisateurService.class)));
        register(DashboardController.class, create(
                "controller.dashboard", DashboardController.class,
                new Class<?>[]{DashboardService.class}, getBean(DashboardService.class)));
        register(GestionComptesController.class, createOuDefaut(
                "controller.gestionComptes", GestionComptesController.class,
                "ma.dental_ops.ui.controller.GestionComptesController",
                new Class<?>[]{GestionComptesService.class, CabinetService.class},
                getBean(GestionComptesService.class), getBean(CabinetService.class)));
    }

    private <T> void register(Class<T> contract, T bean) {
        beans.put(contract, bean);
    }

    private <T> T create(
            String propertyKey,
            Class<T> contract,
            Class<?>[] parameterTypes,
            Object... arguments) {
        return instancier(requiredProperty(propertyKey), contract, parameterTypes, arguments);
    }

    /** Comme create, mais utilise la classe par defaut si la cle est absente du fichier. */
    private <T> T createOuDefaut(
            String propertyKey,
            Class<T> contract,
            String classeParDefaut,
            Class<?>[] parameterTypes,
            Object... arguments) {
        String configuree = properties.getProperty(propertyKey);
        String className = configuree == null || configuree.isBlank() ? classeParDefaut : configuree.trim();
        return instancier(className, contract, parameterTypes, arguments);
    }

    private <T> T instancier(
            String className,
            Class<T> contract,
            Class<?>[] parameterTypes,
            Object... arguments) {
        try {
            Class<?> implementation = Class.forName(className);
            if (!contract.isAssignableFrom(implementation)) {
                throw new IllegalStateException(
                        className + " n'implemente pas " + contract.getName());
            }
            Object bean = implementation
                    .getDeclaredConstructor(parameterTypes)
                    .newInstance(arguments);
            return contract.cast(bean);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Classe configuree introuvable : " + className, e);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Constructeur d'injection introuvable sur " + className, e);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Impossible de creer le composant " + className, e);
        }
    }

    private String requiredProperty(String key) {
        String value = properties.getProperty(key, DEFAULTS.get(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Composant non configure : " + key
                    + " (fichier : " + AppConfig.source() + ")");
        }
        return value.trim();
    }
}
