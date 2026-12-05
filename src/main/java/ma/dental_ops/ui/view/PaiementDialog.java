package ma.dental_ops.ui.view;

import ma.dental_ops.common.enums.ModePaiement;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.PaiementRequestDTO;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/** Caisse : saisie d'un encaissement sur une facture (montant proposé = reste à payer). */
public class PaiementDialog extends JDialog {
    private final FactureDTO facture;
    private final JTextField champMontant = new JTextField(12);
    private final JComboBox<ModePaiement> choixMode = new JComboBox<>(ModePaiement.values());
    private PaiementRequestDTO demande;

    public PaiementDialog(Window parent, FactureDTO facture) {
        super(parent, "Encaisser - facture n° " + facture.getId(), ModalityType.APPLICATION_MODAL);
        this.facture = facture;

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        ligne(form, c, 0, "Montant de la facture :", new JLabel(formaterMAD(facture.getMontantTotal())));
        ligne(form, c, 1, "Déjà payé :", new JLabel(formaterMAD(facture.getMontantPaye())));
        JLabel reste = new JLabel(formaterMAD(facture.getResteAPayer()));
        reste.setFont(reste.getFont().deriveFont(Font.BOLD));
        reste.setForeground(Theme.ERROR);
        ligne(form, c, 2, "Reste à payer :", reste);
        champMontant.setText(facture.getResteAPayer().toPlainString().replace('.', ','));
        ligne(form, c, 3, "Montant encaissé (MAD) :", champMontant);
        ligne(form, c, 4, "Mode de paiement :", choixMode);

        JButton valider = new JButton("Encaisser");
        JButton annuler = new JButton("Annuler");
        valider.addActionListener(e -> valider());
        annuler.addActionListener(e -> dispose());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(annuler);
        boutons.add(valider);
        getRootPane().setDefaultButton(valider);

        add(form, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    private void valider() {
        BigDecimal montant = lireMontant(champMontant.getText());
        if (montant == null || montant.signum() <= 0) {
            JOptionPane.showMessageDialog(this, "Saisissez un montant valide (ex. 300 ou 300,50).",
                    "Montant invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ModePaiement mode = (ModePaiement) choixMode.getSelectedItem();
        demande = new PaiementRequestDTO(facture.getId(), montant, mode == null ? null : mode.name());
        dispose();
    }

    public boolean estValide() {
        return demande != null;
    }

    public PaiementRequestDTO getDemande() {
        return demande;
    }

    /** Lit un montant saisi « 1 250,50 » ou « 1250.50 » ; null si illisible. */
    static BigDecimal lireMontant(String texte) {
        if (texte == null) return null;
        String nettoye = texte.replace("MAD", "").replace(" ", "").replace(" ", "").replace(" ", "").trim().replace(',', '.');
        if (nettoye.isEmpty()) return null;
        try {
            return new BigDecimal(nettoye);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void ligne(JPanel form, GridBagConstraints c, int y, String libelle, JComponent valeur) {
        c.gridx = 0;
        c.gridy = y;
        form.add(new JLabel(libelle), c);
        c.gridx = 1;
        form.add(valeur, c);
    }
}
