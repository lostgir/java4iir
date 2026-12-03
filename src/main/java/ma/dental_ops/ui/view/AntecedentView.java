package ma.dental_ops.ui.view;

import ma.dental_ops.controller.AntecedentController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;

public class AntecedentView extends JFrame {

    private final AntecedentController controller;

    private JComboBox<String> patientCombo;
    private JTextField libelleField;
    private JComboBox<String> categorieCombo;
    private JComboBox<String> risqueCombo;
    private JTextArea commentaireArea;

    private JTable table;
    private DefaultTableModel model;

    public AntecedentView(Connection connection) {
        controller = new AntecedentController(connection);

        setTitle("DentalSoft - Antécédents médicaux");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construireInterface();
        chargerPatients();
    }

    private void construireInterface() {
        setLayout(new BorderLayout(12, 12));

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 10, 10));
        formulaire.setBorder(BorderFactory.createTitledBorder(
                "Informations de l'antécédent"));

        patientCombo = new JComboBox<>();
        libelleField = new JTextField();

        categorieCombo = new JComboBox<>(new String[]{
                "Médical", "Chirurgical", "Familial", "Dentaire", "Autre"
        });

        risqueCombo = new JComboBox<>(new String[]{
                "FAIBLE", "MOYEN", "ELEVE"
        });

        commentaireArea = new JTextArea(3, 20);
        commentaireArea.setLineWrap(true);

        formulaire.add(new JLabel("Patient :"));
        formulaire.add(patientCombo);

        formulaire.add(new JLabel("Antécédent :"));
        formulaire.add(libelleField);

        formulaire.add(new JLabel("Catégorie :"));
        formulaire.add(categorieCombo);

        formulaire.add(new JLabel("Niveau de risque :"));
        formulaire.add(risqueCombo);

        formulaire.add(new JLabel("Commentaire :"));
        formulaire.add(new JScrollPane(commentaireArea));

        add(formulaire, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"ID", "Libellé", "Catégorie", "Risque", "Commentaire"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton ajouter = new JButton("Ajouter");
        JButton supprimer = new JButton("Supprimer");
        JButton actualiser = new JButton("Actualiser");
        JButton vider = new JButton("Vider");

        ajouter.addActionListener(e -> ajouter());
        supprimer.addActionListener(e -> supprimer());
        actualiser.addActionListener(e -> chargerTable());
        vider.addActionListener(e -> viderFormulaire());

        boutons.add(ajouter);
        boutons.add(supprimer);
        boutons.add(actualiser);
        boutons.add(vider);

        add(boutons, BorderLayout.SOUTH);

        patientCombo.addActionListener(e -> chargerTable());
    }

    private Long patientSelectionne() {
        Object selected = patientCombo.getSelectedItem();

        if (selected == null) return null;

        try {
            return Long.parseLong(selected.toString().split(" - ")[0]);
        } catch (Exception e) {
            return null;
        }
    }

    private void chargerPatients() {
        try {
            for (String patient : controller.getPatients()) {
                patientCombo.addItem(patient);
            }
            chargerTable();
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void ajouter() {
        try {
            Long patientId = patientSelectionne();

            if (patientId == null || libelleField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Sélectionnez un patient et saisissez un antécédent.");
                return;
            }

            controller.ajouter(
                    patientId,
                    libelleField.getText().trim(),
                    categorieCombo.getSelectedItem().toString(),
                    risqueCombo.getSelectedItem().toString(),
                    commentaireArea.getText().trim()
            );

            JOptionPane.showMessageDialog(this,
                    "Antécédent enregistré avec succès.");

            viderFormulaire();
            chargerTable();

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void supprimer() {
        int ligne = table.getSelectedRow();

        if (ligne < 0) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un antécédent.");
            return;
        }

        try {
            Long patientId = patientSelectionne();
            long antecedentId =
                    Long.parseLong(model.getValueAt(ligne, 0).toString());

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Désactiver cet antécédent ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {
                controller.supprimer(patientId, antecedentId);
                chargerTable();
            }

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void chargerTable() {
        model.setRowCount(0);

        Long patientId = patientSelectionne();
        if (patientId == null) return;

        try {
            for (Object[] ligne : controller.getAntecedents(patientId)) {
                model.addRow(ligne);
            }
        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void viderFormulaire() {
        libelleField.setText("");
        commentaireArea.setText("");
        categorieCombo.setSelectedIndex(0);
        risqueCombo.setSelectedIndex(0);
    }

    private void afficherErreur(Exception e) {
        JOptionPane.showMessageDialog(this,
                e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}