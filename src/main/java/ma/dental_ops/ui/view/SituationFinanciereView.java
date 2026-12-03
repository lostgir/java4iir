package ma.dental_ops.ui.view;

import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/**
 * BF-31 : situation financière d'un patient (totaux + détail des factures), en lecture seule.
 * Les montants sont recalculés à chaque chargement (bouton Actualiser), jamais stockés.
 */
public class SituationFinanciereView extends JDialog {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Color BLEU = new Color(7, 23, 57);
    private static final Color VERT = new Color(20, 83, 45);
    private static final Color ROUGE = new Color(180, 30, 30);

    private final Supplier<ResponseDTO<SituationFinanciereDTO>> chargement;
    private final JLabel totalFacture = valeur();
    private final JLabel totalPaye = valeur();
    private final JLabel reste = valeur();
    private final JLabel impayees = valeur();
    private final JLabel message = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"N° facture", "Date", "Montant", "Payé", "Reste", "Statut"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public SituationFinanciereView(Window parent, String patient,
                                   Supplier<ResponseDTO<SituationFinanciereDTO>> chargement) {
        super(parent, "Situation financière - " + patient, ModalityType.APPLICATION_MODAL);
        this.chargement = chargement;

        JPanel totaux = new JPanel(new GridLayout(1, 4, 10, 10));
        totaux.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        totaux.add(carte("Total facturé", totalFacture));
        totaux.add(carte("Total payé", totalPaye));
        totaux.add(carte("Reste à payer", reste));
        totaux.add(carte("Factures impayées", impayees));

        JScrollPane liste = new JScrollPane(new JTable(model));
        liste.setBorder(BorderFactory.createTitledBorder("Factures"));

        JButton actualiser = new JButton("Actualiser");
        JButton fermer = new JButton("Fermer");
        actualiser.addActionListener(e -> charger());
        fermer.addActionListener(e -> dispose());
        JPanel bas = new JPanel(new BorderLayout());
        bas.setBorder(BorderFactory.createEmptyBorder(0, 15, 5, 5));
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(actualiser);
        boutons.add(fermer);
        bas.add(message, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.EAST);

        add(totaux, BorderLayout.NORTH);
        add(liste, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        setSize(800, 420);
        setLocationRelativeTo(parent);
        charger();
    }

    /** Recharge depuis la base : les totaux sont recalculés par le service (CA-31). */
    private void charger() {
        ResponseDTO<SituationFinanciereDTO> reponse = chargement.get();
        message.setText(reponse.message());
        if (!reponse.succes()) {
            message.setForeground(ROUGE);
            return;
        }
        message.setForeground(Color.DARK_GRAY);
        SituationFinanciereDTO s = reponse.data();

        totalFacture.setText(formaterMAD(s.getTotalFacture()));
        totalFacture.setForeground(BLEU);
        totalPaye.setText(formaterMAD(s.getTotalPaye()));
        totalPaye.setForeground(VERT);
        reste.setText(formaterMAD(s.getResteAPayer()));
        reste.setForeground(s.getResteAPayer().signum() > 0 ? ROUGE : VERT);
        impayees.setText(String.valueOf(s.getNombreFacturesImpayees()));
        impayees.setForeground(BLEU);

        model.setRowCount(0);
        for (FactureDTO f : s.getFactures()) {
            model.addRow(new Object[]{f.getId(), f.getDateFacture().format(FORMAT_DATE),
                    formaterMAD(f.getMontantTotal()), formaterMAD(f.getMontantPaye()),
                    formaterMAD(f.getResteAPayer()), f.getStatut()});
        }
    }

    private static JLabel valeur() {
        JLabel label = new JLabel(formaterMAD(BigDecimal.ZERO));
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
        return label;
    }

    private static JPanel carte(String titre, JLabel valeur) {
        JPanel carte = new JPanel(new GridLayout(2, 1));
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 215, 220)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        carte.add(new JLabel(titre));
        carte.add(valeur);
        return carte;
    }
}
