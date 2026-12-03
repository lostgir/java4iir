
package ma.dental_ops.ui.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PatientView extends JFrame {

    private JTextField txtNom, txtPrenom, txtTelephone, txtEmail, txtRecherche;
    private JTable table;
    private DefaultTableModel model;

    private final Color BLEU = new Color(15, 30, 55);
    private final Color ACTIF = new Color(37, 99, 235);

    public PatientView() {
        setTitle("DentalSoft - Gestion des patients");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initialiserInterface();
    }

    private void initialiserInterface() {

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(new Color(245, 247, 250));
        principal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel titre = new JLabel("Gestion des patients");
        titre.setFont(new Font("Arial", Font.BOLD, 25));
        titre.setForeground(BLEU);

        JLabel sousTitre = new JLabel(
                "Ajouter et consulter les dossiers des patients"
        );

        JPanel entete = new JPanel(new GridLayout(2, 1, 5, 5));
        entete.setBackground(principal.getBackground());
        entete.add(titre);
        entete.add(sousTitre);

        principal.add(entete, BorderLayout.NORTH);

        // FORMULAIRE
        JPanel formulaire = new JPanel(new GridLayout(2, 4, 10, 10));
        formulaire.setBackground(Color.WHITE);
        formulaire.setBorder(BorderFactory.createTitledBorder(
                "Informations du patient"
        ));

        txtNom = new JTextField();
        txtPrenom = new JTextField();
        txtTelephone = new JTextField();
        txtEmail = new JTextField();

        formulaire.add(new JLabel("Nom"));
        formulaire.add(new JLabel("Prénom"));
        formulaire.add(new JLabel("Téléphone"));
        formulaire.add(new JLabel("Email"));

        formulaire.add(txtNom);
        formulaire.add(txtPrenom);
        formulaire.add(txtTelephone);
        formulaire.add(txtEmail);

        // TABLEAU
        String[] colonnes = {
                "ID", "Nom", "Prénom", "Téléphone", "Email"
        };

        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setBackground(BLEU);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);

        // RECHERCHE
        txtRecherche = new JTextField(20);
        JButton btnRechercher = new JButton("Rechercher");
        btnRechercher.addActionListener(e -> rechercher());

        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        recherche.setBackground(principal.getBackground());
        recherche.add(new JLabel("Rechercher :"));
        recherche.add(txtRecherche);
        recherche.add(btnRechercher);

        // BOUTONS
        JButton btnAjouter = creerBouton("Ajouter", ACTIF);
        JButton btnModifier = creerBouton("Modifier", new Color(20, 130, 90));
        JButton btnSupprimer = creerBouton("Supprimer", new Color(190, 50, 50));
        JButton btnVider = creerBouton("Vider", BLEU);

        btnAjouter.addActionListener(e -> ajouterPatient());
        btnModifier.addActionListener(e -> modifierPatient());
        btnSupprimer.addActionListener(e -> supprimerPatient());
        btnVider.addActionListener(e -> viderFormulaire());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.setBackground(principal.getBackground());

        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);
        boutons.add(btnVider);

        JPanel haut = new JPanel(new BorderLayout(10, 10));
        haut.setBackground(principal.getBackground());
        haut.add(formulaire, BorderLayout.NORTH);
        haut.add(boutons, BorderLayout.SOUTH);

        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.setBackground(principal.getBackground());
        centre.add(recherche, BorderLayout.NORTH);
        centre.add(scroll, BorderLayout.CENTER);

        principal.add(haut, BorderLayout.CENTER);
        principal.add(centre, BorderLayout.SOUTH);

        // Ajustement de la disposition
        principal.remove(haut);
        principal.remove(centre);

        JPanel contenu = new JPanel(new BorderLayout(15, 15));
        contenu.setBackground(principal.getBackground());
        contenu.add(entete, BorderLayout.NORTH);

        JPanel milieu = new JPanel(new BorderLayout(15, 15));
        milieu.setBackground(principal.getBackground());
        milieu.add(formulaire, BorderLayout.NORTH);
        milieu.add(scroll, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout());
        bas.setBackground(principal.getBackground());
        bas.add(recherche, BorderLayout.WEST);
        bas.add(boutons, BorderLayout.EAST);

        contenu.add(milieu, BorderLayout.CENTER);
        contenu.add(bas, BorderLayout.SOUTH);

        setContentPane(contenu);
    }

    private JButton creerBouton(String texte, Color couleur) {
        JButton b = new JButton(texte);
        b.setBackground(couleur);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void ajouterPatient() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();

        if (nom.isEmpty() || prenom.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Le nom et le prénom sont obligatoires.");
            return;
        }

        model.addRow(new Object[]{
                model.getRowCount() + 1,
                nom,
                prenom,
                txtTelephone.getText(),
                txtEmail.getText()
        });

        viderFormulaire();
    }

    private void modifierPatient() {
        int ligne = table.getSelectedRow();

        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un patient.");
            return;
        }

        model.setValueAt(txtNom.getText(), ligne, 1);
        model.setValueAt(txtPrenom.getText(), ligne, 2);
        model.setValueAt(txtTelephone.getText(), ligne, 3);
        model.setValueAt(txtEmail.getText(), ligne, 4);

        JOptionPane.showMessageDialog(this,
                "Modification effectuée.");
    }

    private void supprimerPatient() {
        int ligne = table.getSelectedRow();

        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un patient.");
            return;
        }

        model.removeRow(ligne);
    }

    private void rechercher() {
        String recherche = txtRecherche.getText().toLowerCase();

        for (int i = 0; i < model.getRowCount(); i++) {
            String nom = model.getValueAt(i, 1).toString().toLowerCase();
            String prenom = model.getValueAt(i, 2).toString().toLowerCase();

            if (nom.contains(recherche) || prenom.contains(recherche)) {
                table.setRowSelectionInterval(i, i);
                return;
            }
        }

        JOptionPane.showMessageDialog(this, "Patient introuvable.");
    }

    private void viderFormulaire() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtTelephone.setText("");
        txtEmail.setText("");
    }
}
