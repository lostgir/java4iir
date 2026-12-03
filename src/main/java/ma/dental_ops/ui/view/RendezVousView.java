
package ma.dental_ops.ui.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class RendezVousView extends JFrame {

    private JTextField txtPatient;
    private JTextField txtDate;
    private JTextField txtHeure;
    private JTextField txtMotif;

    private JComboBox<String> cmbStatut;
    private JTable table;
    private DefaultTableModel model;

    public RendezVousView() {
        setTitle("DentalSoft - Gestion des rendez-vous");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initialiserInterface();
    }

    private void initialiserInterface() {

        Color bleu = new Color(15, 30, 55);
        Color fond = new Color(245, 247, 250);

        JPanel principal = new JPanel(new BorderLayout(15, 15));
        principal.setBackground(fond);
        principal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel titre = new JLabel("Gestion des rendez-vous");
        titre.setFont(new Font("Arial", Font.BOLD, 25));
        titre.setForeground(bleu);

        JLabel description = new JLabel(
                "Planifier et suivre les rendez-vous du cabinet"
        );

        JPanel entete = new JPanel(new GridLayout(2, 1, 5, 5));
        entete.setBackground(fond);
        entete.add(titre);
        entete.add(description);

        principal.add(entete, BorderLayout.NORTH);

        // FORMULAIRE
        JPanel formulaire = new JPanel(new GridLayout(4, 2, 12, 12));
        formulaire.setBackground(Color.WHITE);
        formulaire.setBorder(BorderFactory.createTitledBorder(
                "Informations du rendez-vous"
        ));

        txtPatient = new JTextField();
        txtDate = new JTextField();
        txtHeure = new JTextField();
        txtMotif = new JTextField();

        cmbStatut = new JComboBox<>(new String[]{
                "EN_ATTENTE",
                "CONFIRME",
                "TERMINE",
                "ANNULE"
        });

        formulaire.add(new JLabel("Nom du patient :"));
        formulaire.add(txtPatient);

        formulaire.add(new JLabel("Date (AAAA-MM-JJ) :"));
        formulaire.add(txtDate);

        formulaire.add(new JLabel("Heure (HH:MM) :"));
        formulaire.add(txtHeure);

        formulaire.add(new JLabel("Motif :"));
        formulaire.add(txtMotif);

        // TABLEAU
        String[] colonnes = {
                "ID", "Patient", "Date", "Heure", "Motif", "Statut"
        };

        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setBackground(bleu);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);

        // BOUTONS
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnVider = new JButton("Vider");

        styliser(btnAjouter, new Color(37, 99, 235));
        styliser(btnModifier, new Color(20, 130, 90));
        styliser(btnSupprimer, new Color(190, 50, 50));
        styliser(btnVider, bleu);

        btnAjouter.addActionListener(e -> ajouterRendezVous());
        btnModifier.addActionListener(e -> modifierRendezVous());
        btnSupprimer.addActionListener(e -> supprimerRendezVous());
        btnVider.addActionListener(e -> vider());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.setBackground(fond);

        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);
        boutons.add(btnVider);

        JPanel milieu = new JPanel(new BorderLayout(15, 15));
        milieu.setBackground(fond);
        milieu.add(formulaire, BorderLayout.NORTH);
        milieu.add(scroll, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout());
        bas.setBackground(fond);
        bas.add(new JLabel("Liste des rendez-vous"), BorderLayout.WEST);
        bas.add(boutons, BorderLayout.EAST);

        principal.add(milieu, BorderLayout.CENTER);
        principal.add(bas, BorderLayout.SOUTH);

        setContentPane(principal);
    }

    private void styliser(JButton bouton, Color couleur) {
        bouton.setBackground(couleur);
        bouton.setForeground(Color.WHITE);
        bouton.setFont(new Font("Arial", Font.BOLD, 12));
        bouton.setFocusPainted(false);
        bouton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void ajouterRendezVous() {

        String patient = txtPatient.getText().trim();
        String date = txtDate.getText().trim();
        String heure = txtHeure.getText().trim();

        if (patient.isEmpty() || date.isEmpty() || heure.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir le patient, la date et l'heure.");
            return;
        }

        model.addRow(new Object[]{
                model.getRowCount() + 1,
                patient,
                date,
                heure,
                txtMotif.getText(),
                cmbStatut.getSelectedItem()
        });

        vider();
    }

    private void modifierRendezVous() {

        int ligne = table.getSelectedRow();

        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un rendez-vous.");
            return;
        }

        model.setValueAt(txtPatient.getText(), ligne, 1);
        model.setValueAt(txtDate.getText(), ligne, 2);
        model.setValueAt(txtHeure.getText(), ligne, 3);
        model.setValueAt(txtMotif.getText(), ligne, 4);
        model.setValueAt(cmbStatut.getSelectedItem(), ligne, 5);

        JOptionPane.showMessageDialog(this,
                "Rendez-vous modifié.");
    }

    private void supprimerRendezVous() {

        int ligne = table.getSelectedRow();

        if (ligne == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un rendez-vous.");
            return;
        }

        model.removeRow(ligne);
    }

    private void vider() {
        txtPatient.setText("");
        txtDate.setText("");
        txtHeure.setText("");
        txtMotif.setText("");
        cmbStatut.setSelectedIndex(0);
    }
}
