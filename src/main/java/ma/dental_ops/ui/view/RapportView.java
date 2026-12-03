
package ma.dental_ops.ui.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class RapportView extends JFrame {

    private JTextField txtDateDebut;
    private JTextField txtDateFin;

    private JLabel lblRecettes;
    private JLabel lblCharges;
    private JLabel lblSolde;

    private DefaultTableModel model;

    public RapportView() {
        setTitle("DentalSoft - Rapports financiers");
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initialiserInterface();
    }

    private void initialiserInterface() {

        Color bleu = new Color(15, 30, 55);
        Color fond = new Color(245, 247, 250);

        JPanel principal = new JPanel(new BorderLayout(20, 20));
        principal.setBackground(fond);
        principal.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ENTETE
        JLabel titre = new JLabel("Rapports financiers");
        titre.setFont(new Font("Arial", Font.BOLD, 26));
        titre.setForeground(bleu);

        JLabel description = new JLabel(
                "Suivi des recettes, des charges et du solde du cabinet"
        );

        JPanel entete = new JPanel(new GridLayout(2, 1, 5, 5));
        entete.setBackground(fond);
        entete.add(titre);
        entete.add(description);

        principal.add(entete, BorderLayout.NORTH);

        // FILTRE PAR PERIODE
        JPanel filtre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtre.setBackground(Color.WHITE);
        filtre.setBorder(BorderFactory.createTitledBorder(
                "Filtrer par période"
        ));

        txtDateDebut = new JTextField(10);
        txtDateFin = new JTextField(10);

        JButton btnFiltrer = new JButton("Filtrer");
        styliser(btnFiltrer, new Color(37, 99, 235));

        filtre.add(new JLabel("Date début :"));
        filtre.add(txtDateDebut);

        filtre.add(new JLabel("Date fin :"));
        filtre.add(txtDateFin);

        filtre.add(btnFiltrer);

        btnFiltrer.addActionListener(e -> filtrer());

        // CARTES FINANCIERES
        JPanel cartes = new JPanel(new GridLayout(1, 3, 15, 15));
        cartes.setBackground(fond);

        lblRecettes = new JLabel("0.00 MAD");
        lblCharges = new JLabel("0.00 MAD");
        lblSolde = new JLabel("0.00 MAD");

        cartes.add(creerCarte(
                "RECETTES",
                lblRecettes,
                new Color(20, 130, 90)
        ));

        cartes.add(creerCarte(
                "CHARGES",
                lblCharges,
                new Color(220, 140, 30)
        ));

        cartes.add(creerCarte(
                "SOLDE",
                lblSolde,
                new Color(37, 99, 235)
        ));

        // TABLEAU
        String[] colonnes = {
                "Type", "Description", "Date", "Montant (MAD)"
        };

        model = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.getTableHeader().setBackground(bleu);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);

        JPanel centre = new JPanel(new BorderLayout(15, 15));
        centre.setBackground(fond);

        JPanel haut = new JPanel(new BorderLayout(10, 10));
        haut.setBackground(fond);
        haut.add(filtre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        centre.add(haut, BorderLayout.NORTH);
        centre.add(scroll, BorderLayout.CENTER);

        principal.add(centre, BorderLayout.CENTER);

        setContentPane(principal);
    }

    private JPanel creerCarte(
            String titre,
            JLabel valeur,
            Color couleur
    ) {

        JPanel carte = new JPanel();
        carte.setLayout(new BoxLayout(carte, BoxLayout.Y_AXIS));
        carte.setBackground(Color.WHITE);

        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 238)
                ),
                BorderFactory.createEmptyBorder(25, 20, 25, 20)
        ));

        JLabel titreLabel = new JLabel(titre);
        titreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titreLabel.setForeground(Color.GRAY);

        valeur.setFont(new Font("Arial", Font.BOLD, 23));
        valeur.setForeground(couleur);

        carte.add(titreLabel);
        carte.add(Box.createVerticalStrut(15));
        carte.add(valeur);

        return carte;
    }

    private void styliser(JButton bouton, Color couleur) {
        bouton.setBackground(couleur);
        bouton.setForeground(Color.WHITE);
        bouton.setFont(new Font("Arial", Font.BOLD, 12));
        bouton.setFocusPainted(false);
        bouton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void filtrer() {

        String debut = txtDateDebut.getText().trim();
        String fin = txtDateFin.getText().trim();

        if (debut.isEmpty() || fin.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez saisir les deux dates.");
            return;
        }

        JOptionPane.showMessageDialog(this,
                "Le filtre sera connecté au service financier.");
    }

    // Préparation pour les données provenant de la base de données
    public void actualiserRapport(
            BigDecimal recettes,
            BigDecimal charges
    ) {

        BigDecimal solde = recettes.subtract(charges);

        lblRecettes.setText(recettes + " MAD");
        lblCharges.setText(charges + " MAD");
        lblSolde.setText(solde + " MAD");
    }
}
