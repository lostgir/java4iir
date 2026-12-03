package ma.dental_ops.ui.view;

import ma.dental_ops.ui.controller.PaiementController;
import ma.dental_ops.ui.controller.PaiementController.FactureOption;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;

public class PaiementView extends JFrame {

    private final PaiementController controller;

    private JComboBox<FactureOption> factureCombo;
    private JComboBox<String> modeCombo;

    private JTextField totalField;
    private JTextField payeField;
    private JTextField resteField;
    private JTextField montantField;

    public PaiementView(Connection connection) {
        controller = new PaiementController(connection);

        setTitle("DentalSoft - Encaissement des paiements");
        setSize(750, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construireInterface();
        chargerFactures();
    }

    private void construireInterface() {
        setLayout(new BorderLayout(15, 15));

        JLabel titre = new JLabel("ENCAISSEMENT D'UN PAIEMENT");
        titre.setFont(new Font("Arial", Font.BOLD, 23));
        titre.setForeground(new Color(15, 55, 100));
        titre.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        add(titre, BorderLayout.NORTH);

        JPanel formulaire = new JPanel(new GridLayout(0, 2, 15, 15));
        formulaire.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        factureCombo = new JComboBox<>();

        totalField = creerChamp();
        payeField = creerChamp();
        resteField = creerChamp();
        montantField = creerChamp();

        totalField.setEditable(false);
        payeField.setEditable(false);
        resteField.setEditable(false);

        modeCombo = new JComboBox<>(new String[]{
                "ESPECES", "CARTE", "VIREMENT"
        });

        formulaire.add(new JLabel("Facture / Patient :"));
        formulaire.add(factureCombo);

        formulaire.add(new JLabel("Montant total (MAD) :"));
        formulaire.add(totalField);

        formulaire.add(new JLabel("Déjà payé (MAD) :"));
        formulaire.add(payeField);

        formulaire.add(new JLabel("Reste à payer (MAD) :"));
        formulaire.add(resteField);

        formulaire.add(new JLabel("Montant à encaisser (MAD) :"));
        formulaire.add(montantField);

        formulaire.add(new JLabel("Mode de paiement :"));
        formulaire.add(modeCombo);

        factureCombo.addActionListener(e -> afficherMontants());

        add(formulaire, BorderLayout.CENTER);

        JPanel boutons = new JPanel(new FlowLayout());

        JButton encaisser = new JButton("Encaisser");
        JButton actualiser = new JButton("Actualiser");
        JButton fermer = new JButton("Fermer");

        encaisser.setBackground(new Color(15, 145, 105));
        encaisser.setForeground(Color.WHITE);

        encaisser.addActionListener(e -> encaisser());
        actualiser.addActionListener(e -> chargerFactures());
        fermer.addActionListener(e -> dispose());

        boutons.add(encaisser);
        boutons.add(actualiser);
        boutons.add(fermer);

        add(boutons, BorderLayout.SOUTH);
    }

    private JTextField creerChamp() {
        JTextField champ = new JTextField();
        champ.setFont(new Font("Arial", Font.PLAIN, 15));
        return champ;
    }

    private void chargerFactures() {
        try {
            factureCombo.removeAllItems();

            for (FactureOption facture : controller.getFactures()) {
                factureCombo.addItem(facture);
            }

            afficherMontants();

        } catch (Exception e) {
            erreur(e);
        }
    }

    private void afficherMontants() {
        FactureOption facture =
                (FactureOption) factureCombo.getSelectedItem();

        if (facture == null) {
            totalField.setText("");
            payeField.setText("");
            resteField.setText("");
            return;
        }

        totalField.setText(facture.total.toString());
        payeField.setText(facture.dejaPaye.toString());
        resteField.setText(facture.reste().toString());
    }

    private void encaisser() {
        try {
            FactureOption facture =
                    (FactureOption) factureCombo.getSelectedItem();

            if (facture == null) {
                JOptionPane.showMessageDialog(this,
                        "Aucune facture à encaisser.");
                return;
            }

            BigDecimal montant;

            try {
                montant = new BigDecimal(
                        montantField.getText().trim().replace(",", ".")
                );
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Saisissez un montant valide.");
                return;
            }

            String mode = modeCombo.getSelectedItem().toString();

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Confirmer l'encaissement de " + montant + " MAD ?",
                    "Confirmation du paiement",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation != JOptionPane.YES_OPTION) return;

            controller.encaisser(facture.id, montant, mode);

            JOptionPane.showMessageDialog(this,
                    "Paiement enregistré avec succès !");

            montantField.setText("");
            chargerFactures();

        } catch (Exception e) {
            erreur(e);
        }
    }

    private void erreur(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }
}