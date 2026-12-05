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
 * BF-31 / E-03 : situation financière d'un patient (totaux + détail des factures), en lecture seule.
 * Les montants sont recalculés à chaque chargement (bouton Actualiser), jamais stockés.
 * Aux couleurs de la charte (chap. 3.2) : montants réglés en vert, reste à payer en rouge.
 */
public class SituationFinanciereView extends JDialog {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Supplier<ResponseDTO<SituationFinanciereDTO>> chargement;
    private final JLabel totalFacture = new JLabel(formaterMAD(BigDecimal.ZERO));
    private final JLabel totalPaye = new JLabel(formaterMAD(BigDecimal.ZERO));
    private final JLabel reste = new JLabel(formaterMAD(BigDecimal.ZERO));
    private final JLabel impayees = new JLabel("0");
    private final JLabel message = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"N° facture", "Date", "Montant", "Payé", "Reste", "Statut"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public SituationFinanciereView(Window parent, String patient,
                                   Supplier<ResponseDTO<SituationFinanciereDTO>> chargement) {
        super(parent, "Situation financière - " + patient, ModalityType.APPLICATION_MODAL);
        this.chargement = chargement;

        JPanel zone = Charte.zoneTravail();
        zone.add(Charte.enTete("Situation financière", patient + " · consultation en lecture seule"),
                BorderLayout.NORTH);

        // --- Indicateurs : facturé (bleu pétrole), réglé (vert), reste (rouge), impayées (orange) ---
        JPanel totaux = new JPanel(new GridLayout(1, 4, 12, 0));
        totaux.setOpaque(false);
        totaux.add(Charte.carteIndicateur("Total facturé", totalFacture, Charte.BLEU_PETROLE));
        totaux.add(Charte.carteIndicateur("Total réglé", totalPaye, Charte.VERT));
        totaux.add(Charte.carteIndicateur("Reste à régler", reste, Charte.ROUGE));
        totaux.add(Charte.carteIndicateur("Factures impayées", impayees, Charte.ORANGE));

        // --- Détail des factures ---
        JTable table = new JTable(model);
        table.setRowSelectionAllowed(true);
        JScrollPane liste = Charte.tableau(table);
        Charte.alignerADroite(table, 2, 3, 4);
        Charte.badgeStatut(table, 5);
        JLabel titreListe = Charte.libelle("Historique des factures");
        titreListe.setFont(Charte.POLICE_GRAS.deriveFont(15f));
        titreListe.setForeground(Charte.BLEU_PETROLE);
        JPanel blocListe = new JPanel(new BorderLayout(0, 8));
        blocListe.setOpaque(false);
        blocListe.add(titreListe, BorderLayout.NORTH);
        blocListe.add(liste, BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(0, 16));
        centre.setOpaque(false);
        centre.add(totaux, BorderLayout.NORTH);
        centre.add(blocListe, BorderLayout.CENTER);
        zone.add(centre, BorderLayout.CENTER);

        // --- Bas : message du service + boutons ---
        JButton actualiser = Charte.boutonPrincipal("Actualiser");
        JButton fermer = Charte.boutonSecondaire("Fermer");
        actualiser.addActionListener(e -> charger());
        fermer.addActionListener(e -> dispose());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(fermer);
        boutons.add(actualiser);
        message.setFont(Charte.POLICE);
        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(message, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.EAST);
        zone.add(bas, BorderLayout.SOUTH);

        setContentPane(zone);
        setSize(860, 520);
        setMinimumSize(new Dimension(720, 440));
        setLocationRelativeTo(parent);
        charger();
    }

    /** Recharge depuis la base : les totaux sont recalculés par le service (CA-31). */
    private void charger() {
        ResponseDTO<SituationFinanciereDTO> reponse = chargement.get();
        message.setText(reponse.message());
        if (!reponse.succes()) {
            message.setForeground(Charte.ROUGE);
            return;
        }
        SituationFinanciereDTO s = reponse.data();
        message.setForeground(s.getResteAPayer().signum() > 0 ? Charte.ROUGE : Charte.VERT);

        totalFacture.setText(formaterMAD(s.getTotalFacture()));
        totalPaye.setText(formaterMAD(s.getTotalPaye()));
        reste.setText(formaterMAD(s.getResteAPayer()));
        reste.setForeground(s.getResteAPayer().signum() > 0 ? Charte.ROUGE : Charte.VERT);
        impayees.setText(String.valueOf(s.getNombreFacturesImpayees()));
        impayees.setForeground(s.getNombreFacturesImpayees() > 0 ? Charte.ORANGE : Charte.VERT);

        model.setRowCount(0);
        for (FactureDTO f : s.getFactures()) {
            model.addRow(new Object[]{f.getId(), f.getDateFacture().format(FORMAT_DATE),
                    formaterMAD(f.getMontantTotal()), formaterMAD(f.getMontantPaye()),
                    formaterMAD(f.getResteAPayer()), f.getStatut()});
        }
    }
}
