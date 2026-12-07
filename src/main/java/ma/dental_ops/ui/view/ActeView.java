
package ma.dental_ops.ui.view;

import ma.dental_ops.domain.Acte;
import ma.dental_ops.ui.controller.ActeController;
import ma.dental_ops.ui.view.charte.BoutonCharte;
import ma.dental_ops.ui.view.charte.CartePanel;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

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
    private JCheckBox chkActif;

    private JTable table;
    private DefaultTableModel model;

    private Long selectedId = null;

    public ActeView(ActeController controller) {
        this.controller = controller;

        setTitle("DentalSoft - Gestion des interventions");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Charte.tailleInitiale(this, 1000, 760);

        initComponents();
    }

    private void initComponents() {
        Charte.fenetre(this);
        setLayout(new BorderLayout());

        add(Charte.enTete(IconeCharte.Type.CRAYON, "Gestion des interventions",
                "Actes de soins proposés par le cabinet"), BorderLayout.NORTH);

        txtLibelle = Charte.champ(new JTextField(20));
        txtPrix = Charte.champ(new JTextField(20));
        txtDuree = Charte.champ(new JTextField(20));
        txtDescription = new JTextArea(3, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setFont(Charte.TEXTE_NORMAL);
        txtDescription.setForeground(Charte.TEXTE);
        txtDescription.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel champs = new JPanel(new GridBagLayout());
        champs.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        ajouterChamp(champs, gbc, "Libellé", txtLibelle, 0);
        ajouterChamp(champs, gbc, "Prix (MAD)", txtPrix, 1);
        ajouterChamp(champs, gbc, "Durée (minutes)", txtDuree, 2);

        chkActif = new JCheckBox("Acte actif (proposé en consultation)", true);
        chkActif.setOpaque(false);
        chkActif.setFont(Charte.TEXTE_NORMAL);
        chkActif.setForeground(Charte.TEXTE);
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1;
        champs.add(chkActif, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        champs.add(Charte.libelle("Description"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        JScrollPane zoneDescription = Charte.defilement(txtDescription);
        zoneDescription.setBorder(Charte.bordureChamp());
        champs.add(zoneDescription, gbc);

        BoutonCharte btnAjouter = Charte.boutonPrincipal("Ajouter", IconeCharte.Type.PLUS);
        BoutonCharte btnModifier = Charte.boutonSecondaire("Modifier", IconeCharte.Type.CRAYON);
        BoutonCharte btnSupprimer = Charte.boutonDanger("Supprimer", IconeCharte.Type.CORBEILLE);
        BoutonCharte btnVider = Charte.boutonSecondaire("Vider", null);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(btnVider);
        boutons.add(btnSupprimer);
        boutons.add(btnModifier);
        boutons.add(btnAjouter);

        CartePanel carteFormulaire = Charte.carte(20);
        carteFormulaire.setLayout(new BorderLayout(0, 12));
        carteFormulaire.add(titreCarte("Intervention"), BorderLayout.NORTH);
        carteFormulaire.add(champs, BorderLayout.CENTER);
        carteFormulaire.add(boutons, BorderLayout.SOUTH);

        String[] colonnes = {
                "ID", "Libellé", "Description", "Prix (MAD)", "Durée", "Statut"
        };

        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        Charte.styliserTable(table, 40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        CartePanel carteListe = Charte.carte(20);
        carteListe.setLayout(new BorderLayout(0, 12));
        carteListe.add(titreCarte("Liste des interventions"), BorderLayout.NORTH);
        carteListe.add(Charte.defilement(table), BorderLayout.CENTER);

        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setOpaque(false);
        contenu.setBorder(BorderFactory.createEmptyBorder(0, 28, 24, 28));
        contenu.add(carteFormulaire, BorderLayout.NORTH);
        contenu.add(carteListe, BorderLayout.CENTER);
        add(contenu, BorderLayout.CENTER);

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
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(Charte.libelle(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(champ, gbc);
    }

    private static JLabel titreCarte(String texte) {
        JLabel titre = new JLabel(texte);
        titre.setFont(Charte.TITRE_CARTE);
        titre.setForeground(Charte.PETROLE);
        return titre;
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
                .actif(chkActif.isSelected())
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
                    acte.getDureeMinutes(),
                    Boolean.FALSE.equals(acte.getActif()) ? "Inactif" : "Actif"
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

        chkActif.setSelected(!"Inactif".equals(model.getValueAt(ligne, 5)));
    }

    private void vider() {
        selectedId = null;
        txtLibelle.setText("");
        txtPrix.setText("");
        txtDuree.setText("");
        txtDescription.setText("");
        chkActif.setSelected(true);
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
