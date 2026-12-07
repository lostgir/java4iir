package ma.dental_ops.ui.view;

import ma.dental_ops.dto.RapportFinancierDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.ui.controller.RapportController;
import ma.dental_ops.ui.view.charte.CartePanel;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/** Rapport financier : recettes encaissées, charges et solde du cabinet sur une période. */
public class RapportView extends JFrame {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RapportController controller;

    private final JTextField txtDateDebut = Charte.champ(new JTextField(9));
    private final JTextField txtDateFin = Charte.champ(new JTextField(9));
    private final JLabel lblRecettes = new JLabel(formaterMAD(BigDecimal.ZERO));
    private final JLabel lblCharges = new JLabel(formaterMAD(BigDecimal.ZERO));
    private final JLabel lblSolde = new JLabel(formaterMAD(BigDecimal.ZERO));
    private final JLabel message = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Type", "Description", "Date", "Montant"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public RapportView(RapportController controller) {
        this.controller = controller;

        setTitle("DentalSoft - Rapports financiers");
        setSize(1000, 680);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel zone = ElementsVue.zoneTravail(Charte.enTete(IconeCharte.Type.BATIMENT,
                "Rapports financiers", "Recettes encaissées, charges et solde du cabinet"));

        JPanel centre = new JPanel(new BorderLayout(0, 14));
        centre.setOpaque(false);

        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);
        haut.add(barreFiltre(), BorderLayout.NORTH);
        JPanel cartes = new JPanel(new GridLayout(1, 3, 12, 0));
        cartes.setOpaque(false);
        cartes.add(ElementsVue.indicateur("Recettes encaissées", lblRecettes, Charte.VERT));
        cartes.add(ElementsVue.indicateur("Charges", lblCharges, Charte.ORANGE));
        cartes.add(ElementsVue.indicateur("Solde", lblSolde, Charte.PETROLE));
        haut.add(cartes, BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JComponent liste = ElementsVue.tableau(table);
        ElementsVue.alignerADroite(table, 3);
        ElementsVue.largeurs(table, 90, 480, 100, 130);

        message.setFont(Charte.TEXTE_NORMAL);
        message.setForeground(Charte.TEXTE_SECONDAIRE);

        centre.add(haut, BorderLayout.NORTH);
        centre.add(liste, BorderLayout.CENTER);
        centre.add(message, BorderLayout.SOUTH);
        zone.add(centre, BorderLayout.CENTER);
        setContentPane(zone);

        // Par défaut : le mois en cours
        LocalDate aujourdHui = LocalDate.now();
        txtDateDebut.setText(aujourdHui.withDayOfMonth(1).format(FORMAT_DATE));
        txtDateFin.setText(aujourdHui.format(FORMAT_DATE));
        filtrer();
    }

    private JComponent barreFiltre() {
        CartePanel barre = Charte.carte(12);
        barre.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
        txtDateDebut.setToolTipText("JJ/MM/AAAA");
        txtDateFin.setToolTipText("JJ/MM/AAAA");
        txtDateFin.addActionListener(e -> filtrer());

        JButton btnFiltrer = Charte.boutonPrincipal("Afficher", IconeCharte.Type.RECHERCHE);
        btnFiltrer.addActionListener(e -> filtrer());
        JButton btnMois = Charte.boutonSecondaire("Ce mois", null);
        btnMois.addActionListener(e -> periode(LocalDate.now().withDayOfMonth(1), LocalDate.now()));
        JButton btnAnnee = Charte.boutonSecondaire("Cette année", null);
        btnAnnee.addActionListener(e -> periode(LocalDate.now().withDayOfYear(1), LocalDate.now()));

        barre.add(Charte.libelle("Du"));
        barre.add(txtDateDebut);
        barre.add(Charte.libelle("au"));
        barre.add(txtDateFin);
        barre.add(btnFiltrer);
        barre.add(btnMois);
        barre.add(btnAnnee);
        return barre;
    }

    private void periode(LocalDate debut, LocalDate fin) {
        txtDateDebut.setText(debut.format(FORMAT_DATE));
        txtDateFin.setText(fin.format(FORMAT_DATE));
        filtrer();
    }

    private void filtrer() {
        LocalDate debut;
        LocalDate fin;
        try {
            debut = LocalDate.parse(txtDateDebut.getText().trim(), FORMAT_DATE);
            fin = LocalDate.parse(txtDateFin.getText().trim(), FORMAT_DATE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format invalide. Utilisez le format JJ/MM/AAAA.",
                    "Erreur de date", JOptionPane.WARNING_MESSAGE);
            return;
        }
        afficher(controller.rapport(debut, fin));
    }

    private void afficher(ResponseDTO<RapportFinancierDTO> reponse) {
        message.setText(reponse.message() == null ? " " : reponse.message());
        message.setForeground(reponse.succes() ? Charte.TEXTE_SECONDAIRE : Charte.ROUGE);
        if (!reponse.succes()) {
            return;
        }
        RapportFinancierDTO r = reponse.data();
        lblRecettes.setText(formaterMAD(r.getTotalRecettes()));
        lblCharges.setText(formaterMAD(r.getTotalCharges()));
        lblSolde.setText(formaterMAD(r.getSolde()));
        lblSolde.setForeground(r.getSolde().signum() < 0 ? Charte.ROUGE : Charte.PETROLE);

        model.setRowCount(0);
        for (RapportFinancierDTO.Ligne l : r.getLignes()) {
            boolean recette = "RECETTE".equals(l.type());
            model.addRow(new Object[]{
                    recette ? "Recette" : "Charge",
                    l.description(),
                    l.date().format(FORMAT_DATE),
                    (recette ? "+ " : "- ") + formaterMAD(l.montant())
            });
        }
    }
}
