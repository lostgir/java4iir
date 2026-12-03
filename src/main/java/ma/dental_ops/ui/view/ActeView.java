
package ma.dental_ops.ui.view;

import ma.dental_ops.domain.Acte;
import ma.dental_ops.ui.controller.ActeController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class ActeView extends JFrame {

    private final ActeController controller;

    private JTextField txtLibelle;
    private JTextField txtPrix;
    private JTextField txtDuree;
    private JTextArea txtDescription;

    private JTable table;
    private DefaultTableModel model;

    private Long selectedId = null;

    public ActeView(ActeController controller) {
        this.controller = controller;

        setTitle("DentalSoft - Gestion des interventions");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 248, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titre = new JLabel("Gestion des interventions");
        titre.setFont(new Font("Arial", Font.BOLD, 22));
        titre.setForeground(new Color(20, 60, 90));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titre, gbc);

        gbc.gridwidth = 1;

        txtLibelle = new JTextField(20);
        txtPrix = new JTextField(20);
        txtDuree = new JTextField(20);
        txtDescription = new JTextArea(3, 20);
        txtDescription.setLineWrap(true);

        ajouterChamp(panel, gbc, "Libellé :", txtLibelle, 1);
        ajouterChamp(panel, gbc, "Prix (MAD) :", txtPrix, 2);
        ajouterChamp(panel, gbc, "Durée (minutes) :", txtDuree, 3);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Description :"), gbc);

        gbc.gridx = 1;
        panel.add(new JScrollPane(txtDescription), gbc);

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnVider = new JButton("Vider");

        styliser(btnAjouter, new Color(25, 135, 84));
        styliser(btnModifier, new Color(13, 110, 253));
        styliser(btnSupprimer, new Color(220, 53, 69));
        styliser(btnVider, new Color(20, 60, 90));

        JPanel boutons = new JPanel(new FlowLayout());
        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);
        boutons.add(btnVider);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(boutons, gbc);

        String[] colonnes = {
                "ID", "Libellé", "Description", "Prix (MAD)", "Durée"
        };

        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;

        panel.add(new JScrollPane(table), gbc);

        add(panel);

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnVider.addActionListener(e -> vider());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }
        });

        chargerActes();
    }

    private void ajouterChamp(JPanel panel,
                              GridBagConstraints gbc,
                              String label,
                              JTextField champ,
                              int ligne) {

        gbc.gridx = 0;
        gbc.gridy = ligne;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(champ, gbc);
    }

    private void styliser(JButton bouton, Color couleur) {
        bouton.setBackground(couleur);
        bouton.setForeground(Color.WHITE);
        bouton.setFont(new Font("Arial", Font.BOLD, 13));
        bouton.setFocusPainted(false);
    }

    private Acte lireFormulaire() {

        String libelle = txtLibelle.getText().trim();
        String prixTexte = txtPrix.getText().trim();
        String dureeTexte = txtDuree.getText().trim();

        if (libelle.isEmpty() || prixTexte.isEmpty()) {
            throw new IllegalArgumentException(
                    "Le libellé et le prix sont obligatoires."
            );
        }

        BigDecimal prix = new BigDecimal(prixTexte.replace(",", "."));

        Integer duree = dureeTexte.isEmpty()
                ? null
                : Integer.parseInt(dureeTexte);

        return Acte.builder()
                .id(selectedId)
                .libelle(libelle)
                .description(txtDescription.getText().trim())
                .prix(prix)
                .dureeMinutes(duree)
                .build();
    }

    private void ajouter() {
        try {
            Acte acte = lireFormulaire();
            acte.setId(null);

            controller.ajouterActe(acte);

            JOptionPane.showMessageDialog(this,
                    "Acte ajouté avec succès !");

            vider();
            chargerActes();

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void modifier() {
        try {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this,
                        "Sélectionnez un acte à modifier.");
                return;
            }

            controller.modifierActe(lireFormulaire());

            JOptionPane.showMessageDialog(this,
                    "Acte modifié avec succès !");

            vider();
            chargerActes();

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void supprimer() {
        try {
            if (selectedId == null) {
                JOptionPane.showMessageDialog(this,
                        "Sélectionnez un acte à supprimer.");
                return;
            }

            int choix = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment supprimer cet acte ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (choix == JOptionPane.YES_OPTION) {
                controller.supprimerActe(selectedId);

                JOptionPane.showMessageDialog(this,
                        "Acte supprimé avec succès !");

                vider();
                chargerActes();
            }

        } catch (Exception e) {
            afficherErreur(e);
        }
    }

    private void chargerActes() {
        model.setRowCount(0);

        for (Acte acte : controller.afficherActes()) {
            model.addRow(new Object[]{
                    acte.getId(),
                    acte.getLibelle(),
                    acte.getDescription(),
                    acte.getPrix(),
                    acte.getDureeMinutes()
            });
        }
    }

    private void remplirFormulaire() {
        int ligne = table.getSelectedRow();

        if (ligne == -1) return;

        selectedId = Long.parseLong(
                model.getValueAt(ligne, 0).toString()
        );

        txtLibelle.setText(
                model.getValueAt(ligne, 1).toString()
        );

        Object description = model.getValueAt(ligne, 2);
        txtDescription.setText(
                description == null ? "" : description.toString()
        );

        txtPrix.setText(
                model.getValueAt(ligne, 3).toString()
        );

        Object duree = model.getValueAt(ligne, 4);
        txtDuree.setText(
                duree == null ? "" : duree.toString()
        );
    }

    private void vider() {
        selectedId = null;
        txtLibelle.setText("");
        txtPrix.setText("");
        txtDuree.setText("");
        txtDescription.setText("");
        table.clearSelection();
    }

    private void afficherErreur(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Erreur : " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
