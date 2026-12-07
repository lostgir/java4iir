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
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;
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
        setSize(900, 670);
        setMinimumSize(new Dimension(760, 480));
        setDefaultCloseOperation(onLogout != null ? JFrame.DISPOSE_ON_CLOSE : JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initialiserInterface();
    }

    private void initialiserInterface() {
        JPanel enTete;
        if (onLogout != null) {
            JButton deconnexion = Charte.boutonSecondaire("Se déconnecter", IconeCharte.Type.ALIMENTATION);
            deconnexion.addActionListener(e -> {
                dispose();
                onLogout.run();
            });
            enTete = Charte.enTete(IconeCharte.Type.BATIMENT, "Bienvenue dans DentalSoft",
                    "Gestion du cabinet dentaire", deconnexion);
        } else {
            enTete = Charte.enTete(IconeCharte.Type.BATIMENT, "Bienvenue dans DentalSoft",
                    "Gestion du cabinet dentaire");
        }
        JPanel zone = ElementsVue.zoneTravail(enTete);

        // Les menus suivent les droits du rôle connecté (§1.4). Masquer un
        // menu ne suffit pas : chaque service vérifie aussi le droit (BNF-01).
        Session session = Session.getInstance();
        menu.clear();
        JPanel accueil = listeMenus();
        JPanel medical = listeMenus();
        JPanel finances = listeMenus();
        JPanel cabinet = listeMenus();

        // --- Accueil et patients ---
        if (session.peut(Droit.GERER_PATIENTS)) {
            ajouterMenu(accueil, "Gestion des patients", () -> new PatientListView(
                    new PatientController(context.getBean(PatientService.class), context.getBean(UtilisateurService.class)),
                    new CaisseController(context.getBean(CaisseService.class)))
                    .setVisible(true));
        }
        if (session.peut(Droit.GERER_AGENDA)) {
            ajouterMenu(accueil, "Rendez-vous", () -> new RendezVousView(new RendezVousController(
                    context.getBean(RendezVousService.class), context.getBean(PatientService.class)))
                    .setVisible(true));
            ajouterMenu(accueil, "Agenda et indisponibilités",
                    () -> new AgendaView(context.getBean(AgendaController.class)).setVisible(true));
            ajouterMenu(accueil, "File d'attente du jour", this::ouvrirFileAttente);
        }

        // --- Médical ---
        if (session.peut(Droit.GERER_CONSULTATIONS)) {
            ajouterMenu(medical, "Consultations médicales",
                    () -> new ConsultationView(context.getBean(ConsultationService.class)).setVisible(true));
        }
        if (session.peut(Droit.GERER_DOSSIER_MEDICAL)) {
            ajouterMenu(medical, "Antécédents médicaux",
                    () -> new AntecedentView(context.getBean(AntecedentController.class)).setVisible(true));
        }
        if (session.peut(Droit.GERER_DOCUMENTS_MEDICAUX)) {
            ajouterMenu(medical, "Ordonnances",
                    () -> new OrdonnanceView(context.getBean(OrdonnanceController.class)).setVisible(true));
            ajouterMenu(medical, "Certificats médicaux",
                    () -> new CertificatMedicalView(context.getBean(CertificatMedicalController.class)).setVisible(true));
        }
        if (session.peut(Droit.GERER_REFERENTIELS)) {
            ajouterMenu(medical, "Référentiel des actes",
                    () -> new ActeView(context.getBean(ActeController.class)).setVisible(true));
        }

        // --- Finances ---
        if (session.peut(Droit.CONSULTER_FINANCES)) {
            ajouterMenu(finances, "Facturation", this::ouvrirFacturation);
            ajouterMenu(finances, "Caisse", () -> new CaisseView(new CaisseController(
                    context.getBean(CaisseService.class), context.getBean(PatientService.class)),
                    this::ouvrirFacturation).setVisible(true));
        }
        if (session.peut(Droit.GERER_CHARGES)) {
            ajouterMenu(finances, "Gestion des charges", this::ouvrirCharges);
        }
        if (session.peut(Droit.GERER_CHARGES) && session.peut(Droit.CONSULTER_FINANCES)) {
            ajouterMenu(finances, "Rapports financiers",
                    () -> new RapportView(context.getBean(RapportController.class)).setVisible(true));
        }

        // --- Cabinet ---
        if (session.peut(Droit.CONSULTER_TABLEAU_BORD)) {
            ajouterBouton(cabinet, "Tableau de bord d'activité", this::ouvrirDashboard);
        }
        if (utilisateurConnecte != null && session.peut(Droit.GERER_PROFIL)) {
            ajouterMenu(cabinet, "Mon profil", () -> new MonProfilView(this, this.utilisateurConnecte,
                    context.getBean(UtilisateurController.class), p -> this.utilisateurConnecte = p).setVisible(true));
        }
        if (session.peut(Droit.GERER_UTILISATEURS)) {
            ajouterMenu(cabinet, "Comptes et paramètres du cabinet",
                    () -> new ComptesView(context.getBean(GestionComptesController.class)).setVisible(true));
        }

        // Deux colonnes indépendantes : chaque carte garde sa hauteur et tout le menu tient sans défilement.
        Box gauche = Box.createVerticalBox();
        ajouterSection(gauche, "Accueil et patients", accueil);
        ajouterSection(gauche, "Finances", finances);
        Box droite = Box.createVerticalBox();
        ajouterSection(droite, "Médical", medical);
        ajouterSection(droite, "Cabinet", cabinet);
        JPanel sections = new JPanel(new GridLayout(1, 2, 16, 0));
        sections.setBackground(Charte.FOND);
        for (Box colonne : new Box[]{gauche, droite}) {
            JPanel enHaut = new JPanel(new BorderLayout());
            enHaut.setOpaque(false);
            enHaut.add(colonne, BorderLayout.NORTH);
            sections.add(enHaut);
        }
        JPanel haut = new JPanel(new BorderLayout());
        haut.setBackground(Charte.FOND);
        haut.add(sections, BorderLayout.NORTH);
        JScrollPane defilement = Charte.defilement(haut);
        defilement.getViewport().setBackground(Charte.FOND);
        zone.add(defilement, BorderLayout.CENTER);
        setContentPane(zone);
    }

    private static JPanel listeMenus() {
        JPanel liste = new JPanel(new GridLayout(0, 1, 0, 4));
        liste.setOpaque(false);
        return liste;
    }

    /** Ajoute un écran au menu principal et à la barre latérale du tableau de bord. */
    private void ajouterMenu(JPanel liste, String texte, Runnable action) {
        menu.put(texte, action);
        ajouterBouton(liste, texte, action);
    }

    private static void ajouterBouton(JPanel liste, String texte, Runnable action) {
        JButton bouton = Charte.boutonSecondaire(texte, IconeCharte.Type.CHEVRON_DROITE);
        bouton.setHorizontalAlignment(SwingConstants.LEFT);
        bouton.addActionListener(e -> action.run());
        liste.add(bouton);
    }

    /** Ajoute une carte de menus ; rien si le rôle n'a accès à aucun menu de la section. */
    private static void ajouterSection(Box colonne, String titre, JPanel liste) {
        if (liste.getComponentCount() == 0) {
            return;
        }
        JLabel t = new JLabel(titre);
        t.setFont(Charte.TITRE_CARTE);
        t.setForeground(Charte.PETROLE);
        JPanel contenu = new JPanel(new BorderLayout(0, 10));
        contenu.setOpaque(false);
        contenu.add(t, BorderLayout.NORTH);
        contenu.add(liste, BorderLayout.CENTER);
        JPanel carte = Charte.carte(14);
        carte.setLayout(new BorderLayout());
        carte.add(contenu, BorderLayout.NORTH);
        if (colonne.getComponentCount() > 0) {
            colonne.add(Box.createVerticalStrut(12));
        }
        colonne.add(carte);
    }

    private void ouvrirFacturation() {
        new FactureView(context.getBean(FacturationService.class)).setVisible(true);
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
