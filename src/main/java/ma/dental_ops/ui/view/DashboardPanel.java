
package ma.dental_ops.ui.view;

import ma.dental_ops.service.implementation.DashboardServiceImpl;
import ma.dental_ops.ui.controller.DashboardController;

import ma.dental_ops.repository.jdbcMySql.ActeRepositoryImpl;
import ma.dental_ops.repository.jdbcMySql.OrdonnanceRepositoryImpl;
import ma.dental_ops.repository.jdbcMySql.OrdonnanceMedicamentRepositoryImpl;
import ma.dental_ops.repository.jdbcMySql.MedicamentRepositoryImpl;
import ma.dental_ops.repository.jdbcMySql.CertificatMedicalRepositoryImpl;

import ma.dental_ops.service.implementation.ActeServiceImpl;
import ma.dental_ops.service.implementation.OrdonnanceServiceImpl;
import ma.dental_ops.service.implementation.CertificatMedicalServiceImpl;

import ma.dental_ops.ui.controller.ActeController;
import ma.dental_ops.ui.controller.OrdonnanceController;
import ma.dental_ops.ui.controller.CertificatMedicalController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

public class DashboardPanel extends JPanel {

    private final Color petrolBlue = new Color(15, 85, 96);
    private final Color turquoise = new Color(14, 140, 151);
    private final Color background = new Color(245, 250, 251);
    private final Color textColor = new Color(11, 60, 73);

    private JLabel rendezVousJourValue;
    private JLabel rendezVousMoisValue;
    private JLabel patientsRecusValue;
    private JLabel consultationsValue;

    private final DashboardController controller;

    public DashboardPanel() {
        this(new DashboardController(new DashboardServiceImpl()));
    }

    public DashboardPanel(DashboardController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(20, 20));
        setBackground(background);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        construireInterface();
        chargerStatistiques();
    }

    // Construction de l'interface
    private void construireInterface() {

        // En-tête
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Tableau de bord");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(petrolBlue);

        JLabel subtitle = new JLabel(
                "Bienvenue dans votre espace de gestion DentalSoft"
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(textColor);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        // Contenu
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Cartes statistiques
        JPanel statistics = new JPanel(new GridLayout(1, 4, 15, 15));
        statistics.setOpaque(false);

        rendezVousJourValue = new JLabel("...");
        rendezVousMoisValue = new JLabel("...");
        patientsRecusValue = new JLabel("...");
        consultationsValue = new JLabel("...");

        statistics.add(createStatCard(
                "Rendez-vous aujourd'hui",
                rendezVousJourValue,
                "Planning du jour"
        ));

        statistics.add(createStatCard(
                "Rendez-vous du mois",
                rendezVousMoisValue,
                "Hors rendez-vous annulés"
        ));

        statistics.add(createStatCard(
                "Patients reçus",
                patientsRecusValue,
                "Patients ayant terminé leur rendez-vous"
        ));

        statistics.add(createStatCard(
                "Consultations",
                consultationsValue,
                "Consultations enregistrées"
        ));

        content.add(statistics);
        content.add(Box.createVerticalStrut(25));

        // Accès rapide aux fonctionnalités
        JPanel activity = createSection("Gestion médicale");

        JPanel boutons = new JPanel(new GridLayout(1, 3, 15, 15));
        boutons.setOpaque(false);

        JButton btnActes = creerBouton("Gestion des actes");
        JButton btnOrdonnances = creerBouton("Gestion des ordonnances");
        JButton btnCertificats = creerBouton("Certificats médicaux");

        btnActes.addActionListener(e -> ouvrirActes());
        btnOrdonnances.addActionListener(e -> ouvrirOrdonnances());
        btnCertificats.addActionListener(e -> ouvrirCertificats());

        boutons.add(btnActes);
        boutons.add(btnOrdonnances);
        boutons.add(btnCertificats);

        activity.add(boutons, BorderLayout.CENTER);

        content.add(activity);

        add(content, BorderLayout.CENTER);
    }

    // Création des cartes statistiques
    private JPanel createStatCard(
            String title,
            JLabel valueLabel,
            String description) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 235, 237)
                ),
                new EmptyBorder(18, 15, 18, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(textColor);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 30));
        valueLabel.setForeground(turquoise);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        descriptionLabel.setForeground(Color.GRAY);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(descriptionLabel);

        return card;
    }

    // Création d'une section
    private JPanel createSection(String title) {

        JPanel section = new JPanel(new BorderLayout(10, 15));
        section.setBackground(Color.WHITE);

        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 235, 237)
                ),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel sectionTitle = new JLabel(title);
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 17));
        sectionTitle.setForeground(petrolBlue);

        section.add(sectionTitle, BorderLayout.NORTH);

        return section;
    }

    // Chargement des statistiques
    private void chargerStatistiques() {

        try {
            LocalDate aujourdHui = LocalDate.now();
            LocalDate debutMois = aujourdHui.withDayOfMonth(1);

            long rendezVousJour =
                    controller.afficherNombreRendezVousDuJour();

            long rendezVousMois =
                    controller.afficherNombreRendezVous(
                            debutMois, aujourdHui
                    );

            long patientsRecus =
                    controller.afficherNombrePatientsRecus(
                            debutMois, aujourdHui
                    );

            long consultations =
                    controller.afficherNombreConsultations(
                            debutMois, aujourdHui
                    );

            rendezVousJourValue.setText(String.valueOf(rendezVousJour));
            rendezVousMoisValue.setText(String.valueOf(rendezVousMois));
            patientsRecusValue.setText(String.valueOf(patientsRecus));
            consultationsValue.setText(String.valueOf(consultations));

        } catch (RuntimeException e) {

            e.printStackTrace();

            rendezVousJourValue.setText("!");
            rendezVousMoisValue.setText("!");
            patientsRecusValue.setText("!");
            consultationsValue.setText("!");

            System.err.println(
                    "Erreur lors du chargement du tableau de bord : "
                            + e.getMessage()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Impossible de charger les statistiques.\n"
                            + "Vérifiez la connexion à la base de données.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Création des boutons
    private JButton creerBouton(String texte) {

        JButton bouton = new JButton(texte);

        bouton.setFont(new Font("SansSerif", Font.BOLD, 14));
        bouton.setBackground(turquoise);
        bouton.setForeground(Color.WHITE);
        bouton.setFocusPainted(false);
        bouton.setPreferredSize(new Dimension(200, 55));

        return bouton;
    }

    // US-09 : Gestion des actes
    private void ouvrirActes() {

        ActeRepositoryImpl repository = new ActeRepositoryImpl();

        ActeServiceImpl service = new ActeServiceImpl(repository);

        ActeController controller = new ActeController(service);

        new ActeView(controller).setVisible(true);
    }

    // US-10 : Gestion des ordonnances
    private void ouvrirOrdonnances() {

        OrdonnanceRepositoryImpl ordonnanceRepo =
                new OrdonnanceRepositoryImpl();

        OrdonnanceMedicamentRepositoryImpl ligneRepo =
                new OrdonnanceMedicamentRepositoryImpl();

        MedicamentRepositoryImpl medicamentRepo =
                new MedicamentRepositoryImpl();

        OrdonnanceServiceImpl service = new OrdonnanceServiceImpl(
                ordonnanceRepo,
                ligneRepo,
                medicamentRepo
        );

        OrdonnanceController controller = new OrdonnanceController(
                service,
                medicamentRepo
        );

        new OrdonnanceView(controller).setVisible(true);
    }

    // US-11 : Certificats médicaux
    private void ouvrirCertificats() {

        CertificatMedicalRepositoryImpl repository =
                new CertificatMedicalRepositoryImpl();

        CertificatMedicalServiceImpl service =
                new CertificatMedicalServiceImpl(repository);

        CertificatMedicalController controller =
                new CertificatMedicalController(service);

        new CertificatMedicalView(controller).setVisible(true);
    }
}
