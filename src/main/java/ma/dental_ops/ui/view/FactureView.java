package ma.dental_ops.ui.view;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.enums.StatutFacture;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Facture;
import ma.dental_ops.domain.LigneFacture;
import ma.dental_ops.dto.ConsultationFacturable;
import ma.dental_ops.service.api.FacturationService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.PrinterJob;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class FactureView extends JFrame {
    private final FacturationService service;
    private final JComboBox<ConsultationFacturable> consultations = new JComboBox<>();
    private final JComboBox<Facture> factures = new JComboBox<>();
    private final JLabel numero = new JLabel("Aucune facture sélectionnée");
    private final JLabel patient = new JLabel(" ");
    private final JLabel statut = new JLabel(" ");
    private final JLabel total = new JLabel(" ");
    private final JLabel motif = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Intervention", "Quantité", "Prix unitaire (MAD)", "Montant (MAD)"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JButton actualiser = new JButton("Actualiser");
    private final JButton generer = new JButton("Générer");
    private final JButton valider = new JButton("Valider");
    private final JButton annuler = new JButton("Annuler");
    private final JButton previsualiser = new JButton("Prévisualiser");
    private final JButton imprimer = new JButton("Imprimer");
    private Facture courante;
    private boolean busy;
    private boolean remplissage;

    public FactureView(FacturationService service) {
        Session.getInstance().exiger(Droit.CONSULTER_FINANCES);
        this.service = service;
        setTitle("DentalSoft — Facturation");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 680);
        setLocationRelativeTo(null);
        JPanel contenu = new JPanel(new BorderLayout(16, 16));
        contenu.setBackground(Theme.CARD_BG);
        contenu.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JPanel haut = new JPanel(new GridLayout(0, 1, 8, 8));
        haut.setOpaque(false);
        JLabel titre = new JLabel("Facturation");
        titre.setFont(Theme.FONT_TITLE);
        titre.setForeground(Theme.TEAL_DARK);
        haut.add(titre);
        JPanel choix = new JPanel(new BorderLayout(8, 8));
        choix.add(new JLabel("Consultation validée"), BorderLayout.WEST);
        choix.add(consultations, BorderLayout.CENTER);
        choix.add(generer, BorderLayout.EAST);
        haut.add(choix);
        JPanel existantes = new JPanel(new BorderLayout(8, 8));
        existantes.add(new JLabel("Facture enregistrée"), BorderLayout.WEST);
        existantes.add(factures, BorderLayout.CENTER);
        existantes.add(actualiser, BorderLayout.EAST);
        haut.add(existantes);
        factures.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                Object label = value instanceof Facture f
                        ? f.numero() + " — " + f.patientNom() + " — " + f.statut() : value;
                return super.getListCellRendererComponent(list, label, index, selected, focus);
            }
        });
        numero.setFont(Theme.FONT_SUBTITLE.deriveFont(Font.BOLD));
        haut.add(numero);
        haut.add(patient);
        haut.add(statut);
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        JPanel bas = new JPanel(new BorderLayout(8, 12));
        bas.setOpaque(false);
        total.setFont(Theme.FONT_TITLE.deriveFont(23f));
        total.setHorizontalAlignment(SwingConstants.RIGHT);
        bas.add(total, BorderLayout.NORTH);
        bas.add(motif, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(valider);
        actions.add(annuler);
        actions.add(previsualiser);
        actions.add(imprimer);
        bas.add(actions, BorderLayout.SOUTH);
        contenu.add(haut, BorderLayout.NORTH);
        contenu.add(new JScrollPane(table), BorderLayout.CENTER);
        contenu.add(bas, BorderLayout.SOUTH);
        setContentPane(contenu);
        actualiser.addActionListener(e -> charger(null));
        generer.addActionListener(e -> {
            ConsultationFacturable c = (ConsultationFacturable) consultations.getSelectedItem();
            if (c != null) executer(() -> service.generer(c.id()), f -> charger(f.id()));
        });
        factures.addActionListener(e -> {
            if (!busy && !remplissage && factures.getSelectedItem() instanceof Facture f) {
                executer(() -> service.consulter(f.id()), this::afficher);
            }
        });
        valider.addActionListener(e -> {
            Long id = courante.id();
            executer(() -> service.valider(id), f -> charger(f.id()));
        });
        annuler.addActionListener(e -> {
            String raison = JOptionPane.showInputDialog(this, "Motif d'annulation (obligatoire)");
            if (raison != null) {
                Long id = courante.id();
                executer(() -> service.annuler(id, raison), f -> charger(f.id()));
            }
        });
        previsualiser.addActionListener(e -> document(false));
        imprimer.addActionListener(e -> document(true));
        charger(null);
    }

    private record Donnees(List<Facture> factures, List<ConsultationFacturable> consultations) { }

    private void charger(Long selectionId) {
        executer(() -> new Donnees(service.lister(), service.consultationsValidees()), donnees -> {
            remplissage = true;
            try {
                factures.removeAllItems();
                consultations.removeAllItems();
                donnees.factures().forEach(factures::addItem);
                donnees.consultations().forEach(consultations::addItem);
                consultations.setToolTipText(donnees.consultations().isEmpty()
                        ? "Le médecin doit d'abord valider une consultation."
                        : "Choisissez la consultation et son patient.");
                Facture selection = donnees.factures().stream().filter(f -> f.id().equals(selectionId))
                        .findFirst().orElse(donnees.factures().isEmpty() ? null : donnees.factures().get(0));
                factures.setSelectedItem(selection);
                afficher(selection);
            } finally { remplissage = false; }
        });
    }

    private void afficher(Facture f) {
        courante = f;
        model.setRowCount(0);
        numero.setText(f == null ? "Aucune facture sélectionnée" : f.numero());
        patient.setText(f == null ? " " : "Patient — " + f.patientNom());
        statut.setText(f == null ? " " : "Statut — " + f.statut() + "     Date — " + f.date());
        total.setText(f == null ? " " : "Total   " + FactureDocument.montant(f.total()));
        motif.setText(f == null || f.motifAnnulation() == null ? " " : "Annulation — " + f.motifAnnulation());
        if (f != null) {
            for (LigneFacture ligne : f.lignes()) {
                model.addRow(new Object[]{ligne.designation(), ligne.quantite(),
                        FactureDocument.montant(ligne.prixUnitaire()), FactureDocument.montant(ligne.montant())});
            }
        }
    }

    private void document(boolean impression) {
        Long id = courante.id();
        executer(() -> service.consulter(id), facture -> {
            afficher(facture);
            FactureDocument document = new FactureDocument(facture);
            if (impression) imprimer(document);
            else previsualiser(document);
        });
    }

    private void previsualiser(FactureDocument document) {
        PageFormat format = FactureDocument.formatA4();
        JPanel pages = new JPanel();
        pages.setLayout(new BoxLayout(pages, BoxLayout.Y_AXIS));
        for (int page = 0; page < document.nombrePages(format); page++) {
            BufferedImage image = new BufferedImage(794, 1123, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            try {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, image.getWidth(), image.getHeight());
                g.scale(794.0 / 595, 1123.0 / 842);
                document.print(g, format, page);
            } finally { g.dispose(); }
            JLabel label = new JLabel(new ImageIcon(image));
            label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            pages.add(label);
        }
        JDialog fenetre = new JDialog(this, "Prévisualisation de la facture", false);
        fenetre.add(new JScrollPane(pages));
        fenetre.setSize(850, 760);
        fenetre.setLocationRelativeTo(this);
        fenetre.setVisible(true);
    }

    private void imprimer(FactureDocument document) {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Facture DentalSoft");
            job.setPrintable(document, FactureDocument.formatA4());
            if (job.printDialog()) {
                executer(() -> { job.print(); return true; }, ok ->
                        JOptionPane.showMessageDialog(this, "Facture transmise à l'imprimante."));
            }
        } catch (RuntimeException e) { erreur(e); }
    }

    private <T> void executer(Callable<T> operation, Consumer<T> resultat) {
        busy = true;
        activer();
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return operation.call(); }
            @Override protected void done() {
                try {
                    T donnees = get();
                    busy = false;
                    resultat.accept(donnees);
                }
                catch (InterruptedException e) { busy = false; Thread.currentThread().interrupt(); erreur(e); }
                catch (ExecutionException e) {
                    busy = false;
                    afficher(null);
                    erreur(e.getCause());
                } finally { activer(); }
            }
        }.execute();
    }

    private void activer() {
        boolean lecture = !busy && Session.getInstance().peut(Droit.CONSULTER_FINANCES);
        boolean gestion = lecture && Session.getInstance().peut(Droit.GERER_FINANCES);
        actualiser.setEnabled(lecture);
        consultations.setEnabled(lecture);
        factures.setEnabled(lecture);
        generer.setEnabled(gestion && consultations.getSelectedItem() != null);
        valider.setEnabled(gestion && courante != null && courante.statut() == StatutFacture.EN_ATTENTE);
        annuler.setEnabled(gestion && courante != null
                && (courante.statut() == StatutFacture.EN_ATTENTE || courante.statut() == StatutFacture.VALIDEE));
        previsualiser.setEnabled(lecture && courante != null);
        imprimer.setEnabled(lecture && courante != null);
    }

    private void erreur(Throwable e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Facturation", JOptionPane.ERROR_MESSAGE);
    }
}
