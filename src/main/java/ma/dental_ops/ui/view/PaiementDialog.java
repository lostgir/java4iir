package ma.dental_ops.ui.view;

import ma.dental_ops.common.enums.ModePaiement;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.PaiementRequestDTO;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/** Caisse : saisie d'un encaissement sur une facture (montant proposé = reste à payer). */
public class PaiementDialog extends JDialog {
    private final FactureDTO facture;
    private final JTextField champMontant = Charte.champ(new JTextField(14));
    private final JComboBox<ModePaiement> choixMode = Charte.liste(new JComboBox<>(ModePaiement.values()));
    private final JLabel erreurMontant = Charte.erreur();
    private PaiementRequestDTO demande;

    public PaiementDialog(Window parent, FactureDTO facture) {
        super(parent, "Encaisser - facture n° " + facture.getId(), ModalityType.APPLICATION_MODAL);
        this.facture = facture;

        JPanel zone = ElementsVue.zoneTravail(Charte.enTete(IconeCharte.Type.BATIMENT, "Encaisser un paiement",
                "Facture " + (facture.getNumero() != null ? facture.getNumero() : "n° " + facture.getId())));

        JPanel form = Charte.carte(18);
        form.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 16);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        ligne(form, c, 0, "Montant de la facture", montant(facture.getMontantTotal(), Charte.PETROLE));
        ligne(form, c, 1, "Déjà payé", montant(facture.getMontantPaye(), Charte.VERT));
        ligne(form, c, 2, "Reste à payer", montant(facture.getResteAPayer(), Charte.ROUGE));
        champMontant.setText(facture.getResteAPayer().toPlainString().replace('.', ','));
        ligne(form, c, 3, "Montant encaissé (MAD)", champMontant);
        c.gridy = 4;
        form.add(erreurMontant, c);
        ligne(form, c, 5, "Mode de paiement", choixMode);
        zone.add(form, BorderLayout.CENTER);

        JButton valider = Charte.boutonPrincipal("Encaisser", null);
        JButton annuler = Charte.boutonSecondaire("Annuler", null);
        valider.addActionListener(e -> valider());
        annuler.addActionListener(e -> dispose());
        zone.add(ElementsVue.barreBoutons(annuler, valider), BorderLayout.SOUTH);
        getRootPane().setDefaultButton(valider);

        setContentPane(zone);
        pack();
        setLocationRelativeTo(parent);
    }

    private void valider() {
        BigDecimal montant = lireMontant(champMontant.getText());
        if (montant == null || montant.signum() <= 0) {
            erreurMontant.setText("Saisissez un montant valide (ex. 300 ou 300,50).");
            pack();
            champMontant.requestFocusInWindow();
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

    private static JLabel montant(BigDecimal valeur, Color couleur) {
        JLabel l = new JLabel(formaterMAD(valeur));
        l.setFont(Charte.TEXTE_GRAS);
        l.setForeground(couleur);
        return l;
    }

    private static void ligne(JPanel form, GridBagConstraints c, int y, String libelle, JComponent valeur) {
        c.gridx = 0;
        c.gridy = y;
        form.add(Charte.libelle(libelle), c);
        c.gridx = 1;
        form.add(valeur, c);
    }
}
