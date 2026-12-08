package ma.dental_ops.ui.view;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.dto.TableauDeBordFinancier;
import ma.dental_ops.service.implementation.IndicateursFinanciersService;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;
import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;
import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

public final class IndicateursFinanciersPanel extends JPanel {
    private final IndicateursFinanciersService service = new IndicateursFinanciersService();
    private final JTextField debut = Charte.champ(new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10));
    private final JTextField fin = Charte.champ(new JTextField(LocalDate.now().toString(), 10));
    private final JPanel cartes = new JPanel(new GridLayout(1, 0, 8, 0));
    private final JLabel message = Charte.libelle(" ");
    private long demande;
    private Window fenetre;
    private final WindowAdapter focus = new WindowAdapter() {
        @Override public void windowGainedFocus(WindowEvent e) {
            if (isShowing()) actualiser();
        }
    };

    public IndicateursFinanciersPanel() {
        super(new BorderLayout(8, 6));
        setOpaque(false);
        JPanel filtre = new JPanel(new FlowLayout(FlowLayout.LEADING));
        filtre.setOpaque(false);
        filtre.add(Charte.libelle("Trésorerie du"));
        filtre.add(debut);
        filtre.add(Charte.libelle("au"));
        filtre.add(fin);
        JButton appliquer = Charte.boutonSecondaire("Actualiser", IconeCharte.Type.GRAPHIQUE);
        appliquer.addActionListener(e -> actualiser());
        filtre.add(appliquer);
        debut.setToolTipText("Date de début au format AAAA-MM-JJ");
        fin.setToolTipText("Date de fin au format AAAA-MM-JJ");
        debut.addActionListener(e -> actualiser());
        fin.addActionListener(e -> actualiser());
        cartes.setOpaque(false);
        add(filtre, BorderLayout.NORTH);
        add(cartes, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) actualiser();
        });
    }

    @Override public void addNotify() {
        super.addNotify();
        fenetre = SwingUtilities.getWindowAncestor(this);
        if (fenetre != null) fenetre.addWindowFocusListener(focus);
    }

    @Override public void removeNotify() {
        demande++;
        if (fenetre != null) fenetre.removeWindowFocusListener(focus);
        super.removeNotify();
    }

    private void actualiser() {
        long numero = ++demande;
        cartes.removeAll();
        cartes.revalidate();
        cartes.repaint();
        LocalDate du;
        LocalDate au;
        try {
            du = LocalDate.parse(debut.getText().trim());
            au = LocalDate.parse(fin.getText().trim());
        } catch (DateTimeParseException e) {
            message.setText("Saisissez les deux dates au format AAAA-MM-JJ.");
            return;
        }
        message.setText("Chargement…");
        var utilisateur = Session.getInstance().getUtilisateurConnecte();
        new SwingWorker<TableauDeBordFinancier, Void>() {
            @Override protected TableauDeBordFinancier doInBackground() {
                return service.calculer(du, au);
            }

            @Override protected void done() {
                if (numero != demande || utilisateur != Session.getInstance().getUtilisateurConnecte()) return;
                try {
                    afficher(get());
                    message.setText(" ");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    message.setText(e.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void afficher(TableauDeBordFinancier donnees) {
        cartes.add(ElementsVue.indicateur("Paiements encaissés", new JLabel(
                Long.toString(donnees.nombrePaiements())), Charte.PETROLE));
        var totaux = donnees.totaux();
        if (totaux != null && Session.getInstance().peut(Droit.GERER_CHARGES)) {
            cartes.add(ElementsVue.indicateur("Recettes", new JLabel(formaterMAD(totaux.recettes())), Charte.VERT));
            cartes.add(ElementsVue.indicateur("Charges", new JLabel(formaterMAD(totaux.charges())), Charte.PETROLE));
            boolean negatif = totaux.solde().signum() < 0;
            cartes.add(ElementsVue.indicateur(negatif ? "Solde négatif" : "Solde",
                    new JLabel(formaterMAD(totaux.solde())), negatif ? Charte.ROUGE : Charte.PETROLE));
        }
        cartes.revalidate();
        cartes.repaint();
    }
}
