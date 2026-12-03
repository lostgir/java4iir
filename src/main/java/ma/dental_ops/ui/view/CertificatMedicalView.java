
package ma.dental_ops.ui.view;

import ma.dental_ops.domain.CertificatMedical;
import ma.dental_ops.ui.controller.CertificatMedicalController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class CertificatMedicalView extends JFrame {

    private final CertificatMedicalController controller;

    private JTextField txtConsultation;
    private JTextField txtDate;
    private JTextField txtMotif;
    private JTextField txtDuree;
    private JTextArea txtObservations;

    private DefaultTableModel model;

    public CertificatMedicalView(CertificatMedicalController controller) {
        this.controller = controller;

        setTitle("Gestion des certificats médicaux");
        setSize(1000, 650);
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        chargerCertificats();
    }

    private void initComponents() {

        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 248, 250));

        JLabel titre = new JLabel("Gestion des certificats médicaux");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        titre.setForeground(new Color(20, 60, 90));
        titre.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        add(titre, BorderLayout.NORTH);

        JPanel contenu = new JPanel(new BorderLayout(15, 15));
        contenu.setBackground(new Color(245, 248, 250));
        contenu.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // FORMULAIRE
        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setBackground(Color.WHITE);
        formulaire.setBorder(BorderFactory.createTitledBorder("Nouveau certificat médical"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtConsultation = new JTextField(15);
        txtDate = new JTextField(LocalDate.now().toString(), 15);
        txtMotif = new JTextField(20);
        txtDuree = new JTextField(15);
        txtObservations = new JTextArea(4, 30);
        txtObservations.setLineWrap(true);
        txtObservations.setWrapStyleWord(true);

        ajouterChamp(formulaire, gbc, 0, 0, "ID Consultation :", txtConsultation);
        ajouterChamp(formulaire, gbc, 1, 0, "Date :", txtDate);
        ajouterChamp(formulaire, gbc, 0, 1, "Motif :", txtMotif);
        ajouterChamp(formulaire, gbc, 1, 1, "Durée de repos (jours) :", txtDuree);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formulaire.add(new JLabel("Observations :"), gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 3;
        formulaire.add(new JScrollPane(txtObservations), gbc);
        gbc.gridwidth = 1;

        JButton btnAjouter = new JButton("Enregistrer certificat");
        btnAjouter.setBackground(new Color(25, 135, 84));
        btnAjouter.setForeground(Color.WHITE);
        btnAjouter.addActionListener(e -> ajouterCertificat());

        JButton btnVider = new JButton("Vider");
        btnVider.addActionListener(e -> viderFormulaire());

        JPanel actionsFormulaire = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionsFormulaire.setBackground(Color.WHITE);
        actionsFormulaire.add(btnVider);
        actionsFormulaire.add(btnAjouter);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;
        formulaire.add(actionsFormulaire, gbc);

        // TABLEAU
        JPanel tableauPanel = new JPanel(new BorderLayout(10, 10));
        tableauPanel.setBackground(Color.WHITE);
        tableauPanel.setBorder(BorderFactory.createTitledBorder("Liste des certificats"));

        model = new DefaultTableModel(
                new String[]{"ID", "Consultation", "Date", "Motif",
                        "Durée repos", "Observations"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(25);

        tableauPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.setBackground(new Color(220, 53, 69));
        btnSupprimer.setForeground(Color.WHITE);
        btnSupprimer.addActionListener(e -> supprimerCertificat(table));

        JButton btnActualiser = new JButton("Actualiser");
        btnActualiser.addActionListener(e -> chargerCertificats());

        JPanel actionsTableau = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionsTableau.setBackground(Color.WHITE);
        actionsTableau.add(btnActualiser);
        actionsTableau.add(btnSupprimer);

        tableauPanel.add(actionsTableau, BorderLayout.SOUTH);

        contenu.add(formulaire, BorderLayout.NORTH);
        contenu.add(tableauPanel, BorderLayout.CENTER);

        add(contenu, BorderLayout.CENTER);
    }

    private void ajouterChamp(JPanel panel, GridBagConstraints gbc,
                              int x, int y, String label, JTextField champ) {

        gbc.gridx = x * 2;
        gbc.gridy = y;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = x * 2 + 1;
        panel.add(champ, gbc);
    }

    private void ajouterCertificat() {

        try {
            Long consultationId =
                    Long.parseLong(txtConsultation.getText().trim());

            LocalDate date =
                    LocalDate.parse(txtDate.getText().trim());

            String motif = txtMotif.getText().trim();

            Integer duree = txtDuree.getText().trim().isEmpty()
                    ? null
                    : Integer.parseInt(txtDuree.getText().trim());

            CertificatMedical certificat = CertificatMedical.builder()
                    .consultationId(consultationId)
                    .dateCertificat(date)
                    .motif(motif)
                    .dureeRepos(duree)
                    .observations(txtObservations.getText().trim())
                    .build();

            controller.creerCertificat(certificat);

            JOptionPane.showMessageDialog(this,
                    "Certificat médical enregistré avec succès !");

            viderFormulaire();
            chargerCertificats();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur : " + e.getMessage());
        }
    }

    private void chargerCertificats() {

        try {
            model.setRowCount(0);

            for (CertificatMedical certificat : controller.afficherCertificats()) {

                model.addRow(new Object[]{
                        certificat.getId(),
                        certificat.getConsultationId(),
                        certificat.getDateCertificat(),
                        certificat.getMotif(),
                        certificat.getDureeRepos(),
                        certificat.getObservations()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de chargement : " + e.getMessage());
        }
    }

    private void supprimerCertificat(JTable table) {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un certificat.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous supprimer ce certificat ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {
                Long id = Long.parseLong(
                        model.getValueAt(selectedRow, 0).toString());

                controller.supprimerCertificat(id);

                chargerCertificats();

                JOptionPane.showMessageDialog(this,
                        "Certificat supprimé avec succès !");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur : " + e.getMessage());
            }
        }
    }

    private void viderFormulaire() {
        txtConsultation.setText("");
        txtDate.setText(LocalDate.now().toString());
        txtMotif.setText("");
        txtDuree.setText("");
        txtObservations.setText("");
    }
}
