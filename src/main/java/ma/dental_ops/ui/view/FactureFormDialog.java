package ma.dental_ops.ui.view;

import ma.dental_ops.dto.FactureRequestDTO;
import ma.dental_ops.dto.LigneFactureDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/** Caisse : saisie d'une nouvelle facture (lignes désignation / quantité / prix, total calculé). */
public class FactureFormDialog extends JDialog {
    private static final int COL_DESIGNATION = 0;
    private static final int COL_QUANTITE = 1;
    private static final int COL_PRIX = 2;
    private static final int COL_SOUS_TOTAL = 3;

    private final Long patientId;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Désignation (acte, soin…)", "Quantité", "Prix unitaire (MAD)", "Sous-total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column != COL_SOUS_TOTAL; }
        @Override public Class<?> getColumnClass(int column) { return column == COL_QUANTITE ? Integer.class : String.class; }
    };
    private final JTable table = new JTable(model);
    private final JLabel total = new JLabel();
    private FactureRequestDTO demande;

    public FactureFormDialog(Window parent, Long patientId, String patient) {
        super(parent, "Nouvelle facture - " + patient, ModalityType.APPLICATION_MODAL);
        this.patientId = patientId;

        table.setRowHeight(24);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        table.getColumnModel().getColumn(COL_DESIGNATION).setPreferredWidth(280);
        model.addTableModelListener(e -> {
            if (e.getColumn() != COL_SOUS_TOTAL) recalculer();
        });
        ajouterLigne();

        JButton ajouter = new JButton("+ Ajouter une ligne");
        JButton supprimer = new JButton("Supprimer la ligne");
        ajouter.addActionListener(e -> ajouterLigne());
        supprimer.addActionListener(e -> supprimerLigne());
        JPanel outils = new JPanel(new FlowLayout(FlowLayout.LEFT));
        outils.add(ajouter);
        outils.add(supprimer);

        total.setFont(total.getFont().deriveFont(Font.BOLD, 18f));
        total.setForeground(Theme.TEAL_DARK);
        JButton enregistrer = new JButton("Enregistrer la facture");
        JButton annuler = new JButton("Annuler");
        enregistrer.addActionListener(e -> valider());
        annuler.addActionListener(e -> dispose());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(annuler);
        boutons.add(enregistrer);
        JPanel bas = new JPanel(new BorderLayout());
        bas.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 5));
        bas.add(total, BorderLayout.WEST);
        bas.add(boutons, BorderLayout.EAST);

        JPanel centre = new JPanel(new BorderLayout());
        centre.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        centre.add(outils, BorderLayout.NORTH);
        centre.add(new JScrollPane(table), BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        setSize(680, 380);
        setLocationRelativeTo(parent);
        recalculer();
    }

    private void ajouterLigne() {
        model.addRow(new Object[]{"", 1, "", ""});
        int row = model.getRowCount() - 1;
        table.setRowSelectionInterval(row, row);
        table.editCellAt(row, COL_DESIGNATION);
        table.requestFocusInWindow();
    }

    private void supprimerLigne() {
        arreterEdition();
        int row = table.getSelectedRow();
        if (row >= 0) model.removeRow(row);
    }

    private void recalculer() {
        BigDecimal somme = BigDecimal.ZERO;
        for (int row = 0; row < model.getRowCount(); row++) {
            BigDecimal prix = PaiementDialog.lireMontant(String.valueOf(model.getValueAt(row, COL_PRIX)));
            Object quantite = model.getValueAt(row, COL_QUANTITE);
            String sousTotal = "";
            if (prix != null && quantite instanceof Integer q) {
                BigDecimal montant = prix.multiply(BigDecimal.valueOf(q));
                somme = somme.add(montant);
                sousTotal = formaterMAD(montant);
            }
            if (!sousTotal.equals(model.getValueAt(row, COL_SOUS_TOTAL))) {
                model.setValueAt(sousTotal, row, COL_SOUS_TOTAL);
            }
        }
        total.setText("Total : " + formaterMAD(somme));
    }

    private void valider() {
        arreterEdition();
        List<LigneFactureDTO> lignes = new ArrayList<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            String designation = String.valueOf(model.getValueAt(row, COL_DESIGNATION)).trim();
            String prixTexte = String.valueOf(model.getValueAt(row, COL_PRIX)).trim();
            if (designation.isEmpty() && prixTexte.isEmpty()) continue; // ligne vide ignorée
            BigDecimal prix = PaiementDialog.lireMontant(prixTexte);
            Object quantite = model.getValueAt(row, COL_QUANTITE);
            if (prix == null || !(quantite instanceof Integer q)) {
                JOptionPane.showMessageDialog(this, "Ligne " + (row + 1) + " : quantité ou prix invalide.",
                        "Facture incomplète", JOptionPane.WARNING_MESSAGE);
                return;
            }
            lignes.add(new LigneFactureDTO(designation, q, prix));
        }
        if (lignes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ajoutez au moins une ligne.",
                    "Facture vide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        demande = new FactureRequestDTO(patientId, lignes);
        dispose();
    }

    private void arreterEdition() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
    }

    public boolean estValide() {
        return demande != null;
    }

    public FactureRequestDTO getDemande() {
        return demande;
    }
}
