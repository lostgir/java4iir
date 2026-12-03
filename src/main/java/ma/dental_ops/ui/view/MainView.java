
package ma.dental_ops.ui.view;

import ma.dental_ops.config.DataSource;
import ma.dental_ops.service.implementation.ChargeServiceImpl;
import ma.dental_ops.service.implementation.DashboardServiceImpl;
import ma.dental_ops.ui.controller.ChargeController;
import ma.dental_ops.ui.controller.DashboardController;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

public class MainView extends JFrame {

    private final Color SIDEBAR = new Color(15, 30, 55);
    private final Color ACTIVE = new Color(37, 99, 235);
    private final Color BACKGROUND = new Color(245, 247, 250);

    private JButton boutonActif;

    public MainView() {
        setTitle("DentalSoft - Gestion du cabinet dentaire");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initialiserInterface();
    }

    private void initialiserInterface() {

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(BACKGROUND);

        // ================= SIDEBAR =================

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 700));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        // LOGO
        JPanel logoPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        logoPanel.setBackground(SIDEBAR);
        logoPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 15, 35, 15)
        );

        JLabel logo = new JLabel("  DentalSoft");
        logo.setFont(new Font("Arial", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);

        JLabel sousLogo = new JLabel(
                "  Gestion du cabinet dentaire"
        );
        sousLogo.setFont(new Font("Arial", Font.PLAIN, 11));
        sousLogo.setForeground(new Color(170, 185, 205));

        logoPanel.add(logo);
        logoPanel.add(sousLogo);

        sidebar.add(logoPanel);

        // MENU PRINCIPAL
        JLabel menuTitre = new JLabel("  MENU PRINCIPAL");
        menuTitre.setFont(new Font("Arial", Font.BOLD, 11));
        menuTitre.setForeground(new Color(140, 155, 180));
        menuTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitre);
        sidebar.add(Box.createVerticalStrut(15));

        // BOUTONS
        JButton btnDashboard =
                creerBouton("▦   Tableau de bord");

        JButton btnPatients =
                creerBouton("♙   Gestion des patients");

        JButton btnRendezVous =
                creerBouton("▣   Rendez-vous");

        JButton btnCharges =
                creerBouton("▤   Gestion des charges");

        JButton btnAntecedents =
                creerBouton("✚   Antécédents médicaux");

        JButton btnPaiement =
                creerBouton("€   Paiements");

        JButton btnRapports =
                creerBouton("▤   Rapports");

        // AJOUT DES BOUTONS
        ajouterBouton(sidebar, btnDashboard);
        ajouterBouton(sidebar, btnPatients);
        ajouterBouton(sidebar, btnRendezVous);
        ajouterBouton(sidebar, btnCharges);
        ajouterBouton(sidebar, btnAntecedents);
        ajouterBouton(sidebar, btnPaiement);
        ajouterBouton(sidebar, btnRapports);

        sidebar.add(Box.createVerticalGlue());

        // DÉCONNEXION
        JButton btnDeconnexion =
                creerBouton("↪   Déconnexion");

        btnDeconnexion.setForeground(
                new Color(255, 150, 150)
        );

        sidebar.add(btnDeconnexion);
        sidebar.add(Box.createVerticalStrut(25));

        // ================= CONTENU CENTRAL =================

        JPanel contenu = new JPanel(new BorderLayout());
        contenu.setBackground(BACKGROUND);
        contenu.setBorder(
                BorderFactory.createEmptyBorder(35, 40, 35, 40)
        );

        JLabel titre =
                new JLabel("Bienvenue dans DentalSoft");

        titre.setFont(new Font("Arial", Font.BOLD, 27));
        titre.setForeground(SIDEBAR);

        JLabel description = new JLabel(
                "Votre espace de gestion du cabinet dentaire"
        );

        description.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        description.setForeground(
                new Color(110, 120, 135)
        );

        JPanel entete = new JPanel(new GridLayout(2, 1, 5, 5));
        entete.setBackground(BACKGROUND);
        entete.add(titre);
        entete.add(description);

        // CARTES D'ACCUEIL
        JPanel cartes = new JPanel(
                new GridLayout(2, 2, 20, 20)
        );

        cartes.setBackground(BACKGROUND);

        cartes.add(creerCarte(
                "PATIENTS",
                "Gérer les dossiers des patients"
        ));

        cartes.add(creerCarte(
                "RENDEZ-VOUS",
                "Organiser les consultations"
        ));

        cartes.add(creerCarte(
                "CHARGES",
                "Gérer les dépenses du cabinet"
        ));

        cartes.add(creerCarte(
                "RAPPORTS",
                "Consulter les recettes et les charges"
        ));

        contenu.add(entete, BorderLayout.NORTH);
        contenu.add(cartes, BorderLayout.CENTER);

        principal.add(sidebar, BorderLayout.WEST);
        principal.add(contenu, BorderLayout.CENTER);

        add(principal);

        // ================= NAVIGATION =================

        btnDashboard.addActionListener(e -> {
            activerBouton(btnDashboard);
            ouvrirDashboard();
        });

        btnPatients.addActionListener(e -> {
            activerBouton(btnPatients);
            ouvrirPatients();
        });

        btnRendezVous.addActionListener(e -> {
            activerBouton(btnRendezVous);
            ouvrirRendezVous();
        });

        btnCharges.addActionListener(e -> {
            activerBouton(btnCharges);
            ouvrirCharges();
        });

        btnAntecedents.addActionListener(e -> {
            activerBouton(btnAntecedents);
            ouvrirAntecedents();
        });

        btnPaiement.addActionListener(e -> {
            activerBouton(btnPaiement);
            ouvrirPaiement();
        });

        btnRapports.addActionListener(e -> {
            activerBouton(btnRapports);
            ouvrirRapports();
        });

        btnDeconnexion.addActionListener(e -> {

            int choix = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment quitter DentalSoft ?",
                    "Déconnexion",
                    JOptionPane.YES_NO_OPTION
            );

            if (choix == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        activerBouton(btnDashboard);
    }

    // ================= MÉTHODES GRAPHIQUES =================

    private void ajouterBouton(
            JPanel sidebar,
            JButton bouton
    ) {
        bouton.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(bouton);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JButton creerBouton(String texte) {

        JButton bouton = new JButton(texte);

        bouton.setFont(new Font("Arial", Font.BOLD, 13));
        bouton.setForeground(new Color(210, 220, 235));
        bouton.setBackground(SIDEBAR);

        bouton.setHorizontalAlignment(SwingConstants.LEFT);

        bouton.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 10
                )
        );

        bouton.setMaximumSize(new Dimension(250, 52));
        bouton.setPreferredSize(new Dimension(250, 52));

        bouton.setFocusPainted(false);
        bouton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bouton.setOpaque(true);

        return bouton;
    }

    private JPanel creerCarte(
            String titre,
            String description
    ) {

        JPanel carte = new JPanel();
        carte.setLayout(
                new BoxLayout(carte, BoxLayout.Y_AXIS)
        );

        carte.setBackground(Color.WHITE);

        carte.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 238)
                        ),
                        BorderFactory.createEmptyBorder(
                                25, 25, 25, 25
                        )
                )
        );

        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(
                new Font("Arial", Font.BOLD, 16)
        );
        titreLabel.setForeground(ACTIVE);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );
        descriptionLabel.setForeground(Color.GRAY);

        carte.add(titreLabel);
        carte.add(Box.createVerticalStrut(12));
        carte.add(descriptionLabel);

        return carte;
    }

    private void activerBouton(JButton bouton) {

        if (boutonActif != null) {
            boutonActif.setBackground(SIDEBAR);
            boutonActif.setForeground(
                    new Color(210, 220, 235)
            );
        }

        boutonActif = bouton;
        bouton.setBackground(ACTIVE);
        bouton.setForeground(Color.WHITE);
    }

    // ================= CONNEXION =================

    private Connection obtenirConnexion() throws Exception {
        return DataSource.getInstance().getConnection();
    }

    // ================= OUVERTURE DES VUES =================

    private void ouvrirDashboard() {
        try {
            DashboardController controller =
                    new DashboardController(
                            new DashboardServiceImpl()
                    );

            DashboardView view = new DashboardView(controller);

            view.setLocationRelativeTo(null);
            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ouvrirPatients() {
        try {
            PatientView view = new PatientView();
            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ouvrirRendezVous() {
        try {
            RendezVousView view = new RendezVousView();
            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ouvrirCharges() {
        try {
            ChargeController controller =
                    new ChargeController(
                            new ChargeServiceImpl()
                    );

            ChargeView view = new ChargeView(controller);
            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ouvrirAntecedents() {
        try {
            AntecedentView view =
                    new AntecedentView(obtenirConnexion());

            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ouvrirPaiement() {
        try {
            PaiementView view =
                    new PaiementView(obtenirConnexion());

            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ouvrirRapports() {
        try {
            RapportView view = new RapportView();
            view.setVisible(true);

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    // ================= GESTION DES ERREURS =================

    private void afficherErreur(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
