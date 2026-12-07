package ma.dental_ops.ui.view;

import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.ui.controller.ActeController;
import ma.dental_ops.ui.controller.AntecedentController;
import ma.dental_ops.ui.controller.RapportController;
import ma.dental_ops.ui.controller.OrdonnanceController;
import ma.dental_ops.ui.controller.CertificatMedicalController;
import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.config.ApplicationContext;
import ma.dental_ops.service.api.CaisseService;
import ma.dental_ops.service.api.ChargeService;
import ma.dental_ops.service.api.ConsultationService;
import ma.dental_ops.service.api.FacturationService;
import ma.dental_ops.service.api.FileAttenteService;
import ma.dental_ops.service.api.PatientService;
import ma.dental_ops.service.api.RendezVousService;
import ma.dental_ops.service.api.UtilisateurService;
import ma.dental_ops.ui.controller.CaisseController;
import ma.dental_ops.ui.controller.ChargeController;
import ma.dental_ops.ui.controller.DashboardController;
import ma.dental_ops.ui.controller.AgendaController;
import ma.dental_ops.ui.controller.GestionComptesController;
import ma.dental_ops.ui.view.agenda.AgendaView;
import ma.dental_ops.ui.view.comptes.ComptesView;
import ma.dental_ops.ui.controller.PatientController;
import ma.dental_ops.ui.controller.RendezVousController;
import ma.dental_ops.ui.controller.UtilisateurController;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {

    private Utilisateur utilisateurConnecte;
    private final Runnable onLogout;
    private final ApplicationContext context;
    /** Écrans accessibles au rôle connecté (libellé -> ouverture), dans l'ordre du menu. */
    private final java.util.Map<String, Runnable> menu = new java.util.LinkedHashMap<>();

    public MainView() {
        this(null, null);
    }

    public MainView(Utilisateur utilisateurConnecte) {
        this(utilisateurConnecte, null);
    }

    public MainView(Utilisateur utilisateurConnecte, Runnable onLogout) {
        this.utilisateurConnecte = utilisateurConnecte;
        this.onLogout = onLogout;
        this.context = ApplicationContext.getInstance();
        setTitle("DentalSoft - Menu principal");
        setSize(600, 780);
        setDefaultCloseOperation(onLogout != null ? JFrame.DISPOSE_ON_CLOSE : JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initialiserInterface();
    }

    private void initialiserInterface() {
        JPanel principal = new JPanel(new BorderLayout(20, 20));
        principal.setBackground(Color.WHITE);
        principal.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titre = new JLabel("Bienvenue dans DentalSoft", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 26));
        titre.setForeground(new Color(7, 23, 57));

        JLabel sousTitre = new JLabel("Gestion du cabinet dentaire", SwingConstants.CENTER);
        sousTitre.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel entete = new JPanel(new GridLayout(2, 1, 5, 5));
        entete.setBackground(Color.WHITE);
        entete.add(titre);
        entete.add(sousTitre);

        // Les menus suivent les droits du rôle connecté (§1.4). Masquer un
        // menu ne suffit pas : chaque service vérifie aussi le droit (BNF-01).
        Session session = Session.getInstance();
        boolean dashboard = session.peut(Droit.CONSULTER_TABLEAU_BORD);
        boolean charges = session.peut(Droit.GERER_CHARGES);
        boolean consultations = session.peut(Droit.GERER_CONSULTATIONS);
        boolean finances = session.peut(Droit.CONSULTER_FINANCES);
        boolean fileAttente = session.peut(Droit.GERER_AGENDA);
        boolean patients = session.peut(Droit.GERER_PATIENTS);
        boolean profil = utilisateurConnecte != null && session.peut(Droit.GERER_PROFIL);
        boolean rendezVous = session.peut(Droit.GERER_AGENDA);
        boolean caisse = session.peut(Droit.CONSULTER_FINANCES);
        JPanel boutons = new JPanel(new GridLayout(0, 1, 10, 10));
        boutons.setBackground(Color.WHITE);

        // Les entrées du menu servent aussi à la barre latérale du tableau de bord.
        menu.clear();
        if (finances) {
            entree("Facturation", () -> new FactureView(
                    context.getBean(FacturationService.class)).setVisible(true));
        }
        if (consultations) {
            entree("Consultations médicales", () -> new ConsultationView(
                    context.getBean(ConsultationService.class)).setVisible(true));
        }
        if (charges) {
            entree("Gestion des charges", this::ouvrirCharges);
        }
        if (charges && finances) {
            entree("Rapports financiers", () -> new RapportView(
                    context.getBean(RapportController.class)).setVisible(true));
        }
        if (fileAttente) {
            entree("File d'attente du jour", this::ouvrirFileAttente);
        }
        if (patients) {
            entree("Gestion des patients", () -> new PatientListView(
                    new PatientController(context.getBean(PatientService.class), context.getBean(UtilisateurService.class)),
                    new CaisseController(context.getBean(CaisseService.class)))
                    .setVisible(true));
        }
        if (rendezVous) {
            entree("Rendez-vous", () -> new RendezVousView(new RendezVousController(
                    context.getBean(RendezVousService.class), context.getBean(PatientService.class)))
                    .setVisible(true));
            entree("Agenda et indisponibilités",
                    () -> new AgendaView(context.getBean(AgendaController.class)).setVisible(true));
        }
        if (caisse) {
            entree("Caisse", () -> new CaisseView(new CaisseController(
                    context.getBean(CaisseService.class), context.getBean(PatientService.class)),
                    () -> new FactureView(context.getBean(FacturationService.class)).setVisible(true))
                    .setVisible(true));
        }
        if (profil) {
            entree("Mon profil", () -> new MonProfilView(this, this.utilisateurConnecte,
                    context.getBean(UtilisateurController.class), p -> this.utilisateurConnecte = p).setVisible(true));
        }
        if (session.peut(Droit.GERER_REFERENTIELS)) {
            entree("Référentiel des actes",
                    () -> new ActeView(context.getBean(ActeController.class)).setVisible(true));
        }
        if (session.peut(Droit.GERER_DOSSIER_MEDICAL)) {
            entree("Antécédents médicaux",
                    () -> new AntecedentView(context.getBean(AntecedentController.class)).setVisible(true));
        }
        if (session.peut(Droit.GERER_DOCUMENTS_MEDICAUX)) {
            entree("Ordonnances",
                    () -> new OrdonnanceView(context.getBean(OrdonnanceController.class)).setVisible(true));
            entree("Certificats médicaux",
                    () -> new CertificatMedicalView(context.getBean(CertificatMedicalController.class)).setVisible(true));
        }
        if (session.peut(Droit.GERER_UTILISATEURS)) {
            entree("Comptes et paramètres du cabinet",
                    () -> new ComptesView(context.getBean(GestionComptesController.class)).setVisible(true));
        }

        if (dashboard) {
            JButton btnDashboard = new JButton("Tableau de bord d'activité");
            styliserBouton(btnDashboard);
            btnDashboard.addActionListener(e -> ouvrirDashboard());
            boutons.add(btnDashboard);
        }
        menu.forEach((libelle, action) -> {
            JButton bouton = new JButton(libelle);
            styliserBouton(bouton);
            bouton.addActionListener(e -> action.run());
            boutons.add(bouton);
        });
        if (onLogout != null) {
            JButton btnLogout = new JButton("Se déconnecter");
            styliserBouton(btnLogout);
            btnLogout.addActionListener(e -> {
                dispose();
                onLogout.run();
            });
            boutons.add(btnLogout);
        }

        principal.add(entete, BorderLayout.NORTH);
        principal.add(new JScrollPane(boutons), BorderLayout.CENTER);
        add(principal);
    }

    private void entree(String libelle, Runnable action) {
        menu.put(libelle, action);
    }

    private void styliserBouton(JButton bouton) {
        bouton.setFont(new Font("Arial", Font.BOLD, 16));
        bouton.setBackground(new Color(20, 83, 45));
        bouton.setForeground(Color.WHITE);
        bouton.setFocusPainted(false);
        bouton.setPreferredSize(new Dimension(300, 60));
    }

    private void ouvrirFileAttente() {
        JFrame fenetre = new JFrame("DentalSoft - Arrivées et file d'attente");
        fenetre.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        fenetre.setContentPane(creerFileAttente());
        fenetre.setSize(800, 540);
        fenetre.setLocationRelativeTo(this);
        fenetre.setVisible(true);
    }

    private FileAttenteView creerFileAttente() {
        return new FileAttenteView(context.getBean(FileAttenteService.class));
    }

    private void ouvrirDashboard() {
        DashboardController controller = context.getBean(DashboardController.class);
        DashboardView view = new DashboardView(controller, this::creerFileAttente, menu);
        view.setVisible(true);
    }

    private void ouvrirCharges() {
        ChargeController controller = new ChargeController(context.getBean(ChargeService.class), utilisateurConnecte);
        ChargeView view = new ChargeView(controller);
        view.setVisible(true);
    }
}
