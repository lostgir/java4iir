package ma.dental_ops.ui.view;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.enums.ModePaiement;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.dto.CaisseJourDTO;
import ma.dental_ops.dto.FactureDTO;
import ma.dental_ops.dto.PaiementDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.ui.controller.CaisseController;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/**
 * Module Caisse et pilotage :
 * <ul>
 *   <li>onglet « Factures patient » : situation financière (BF-31), nouvelle facture, encaissement, annulation ;</li>
 *   <li>onglet « Encaissements du jour » : total encaissé par mode de paiement et détail.</li>
 * </ul>
 * La secrétaire gère (G) ; le médecin consulte seulement (C) : les boutons d'action lui sont masqués,
 * et le service refuse de toute façon (BNF-01).
 */
public class CaisseView extends JFrame {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Color VERT = new Color(20, 83, 45);

    private final CaisseController controller;
    private final boolean gestion = Session.getInstance().peut(Droit.GERER_FINANCES);

    // --- Onglet Factures patient ---
    private final JTextField recherche = new JTextField(16);
    private final DefaultTableModel patientsModel = tableModel("ID", "Nom", "Prénom", "Téléphone");
    private final JTable patientsTable = new JTable(patientsModel);
    private final JLabel patientTitre = new JLabel("Sélectionnez un patient");
    private final JLabel totalFacture = valeur();
    private final JLabel totalPaye = valeur();
    private final JLabel reste = valeur();
    private final JLabel impayees = valeur();
    private final DefaultTableModel facturesModel = tableModel("N° facture", "Date", "Montant", "Payé", "Reste", "Statut");
    private final JTable facturesTable = new JTable(facturesModel);
    private final JLabel messagePatient = new JLabel(" ");
    private SituationFinanciereDTO situation;
    private JButton btnNouvelle;
    private JButton btnEncaisser;
    private JButton btnAnnuler;

    // --- Onglet Encaissements du jour ---
    private final JTextField champDate = new JTextField(10);
    private final JLabel jourTotal = valeur();
    private final JLabel jourEspeces = valeur();
    private final JLabel jourCarte = valeur();
    private final JLabel jourVirement = valeur();
    private final DefaultTableModel paiementsModel = tableModel("N° paiement", "Facture", "Patient", "Mode", "Montant");
    private final JLabel messageJour = new JLabel(" ");
    private LocalDate jour = LocalDate.now();

    public CaisseView(CaisseController controller) {
        this.controller = controller;
        setTitle("DentalSoft - Caisse");
        setSize(1150, 680);
        setMinimumSize(new Dimension(950, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(Theme.FONT_LABEL);
        onglets.addTab("Factures patient", ongletFactures());
        onglets.addTab("Encaissements du jour", ongletJour());
        onglets.addChangeListener(e -> { if (onglets.getSelectedIndex() == 1) chargerJour(); });

        add(entete(), BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);

        chargerPatients();
        afficherSituation(null);
        chargerJour();
    }

    // =================================================================
    // Construction
    // =================================================================

    private JComponent entete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(Theme.TEAL_BUTTON);
        entete.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel titre = new JLabel("Caisse");
        titre.setFont(Theme.FONT_TITLE.deriveFont(24f));
        titre.setForeground(Color.WHITE);
        JLabel sousTitre = new JLabel(gestion
                ? "Factures, encaissements et suivi du jour"
                : "Consultation de la facturation (lecture seule)");
        sousTitre.setFont(Theme.FONT_SUBTITLE);
        sousTitre.setForeground(new Color(0xCF, 0xE8, 0xE9));
        JPanel textes = new JPanel(new GridLayout(2, 1));
        textes.setOpaque(false);
        textes.add(titre);
        textes.add(sousTitre);
        entete.add(textes, BorderLayout.WEST);
        return entete;
    }

    private JComponent ongletFactures() {
        // Gauche : recherche + liste des patients
        JPanel gauche = new JPanel(new BorderLayout(5, 5));
        gauche.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));
        JPanel barre = new JPanel(new BorderLayout(5, 0));
        JButton chercher = new JButton("Rechercher");
        barre.add(new JLabel("Nom ou téléphone :"), BorderLayout.NORTH);
        barre.add(recherche, BorderLayout.CENTER);
        barre.add(chercher, BorderLayout.EAST);
        chercher.addActionListener(e -> chargerPatients());
        recherche.addActionListener(e -> chargerPatients());
        patientsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientsTable.setRowHeight(24);
        patientsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        patientsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chargerSituation();
        });
        gauche.add(barre, BorderLayout.NORTH);
        gauche.add(new JScrollPane(patientsTable), BorderLayout.CENTER);

        // Droite : situation financière + factures + actions
        JPanel droite = new JPanel(new BorderLayout(5, 8));
        droite.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));
        patientTitre.setFont(Theme.FONT_LABEL.deriveFont(Font.BOLD, 18f));
        patientTitre.setForeground(Theme.TEAL_DARK);

        JPanel cartes = new JPanel(new GridLayout(1, 4, 10, 10));
        cartes.add(carte("Total facturé", totalFacture));
        cartes.add(carte("Total payé", totalPaye));
        cartes.add(carte("Reste à payer", reste));
        cartes.add(carte("Factures impayées", impayees));
        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.add(patientTitre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        facturesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        facturesTable.setRowHeight(24);
        aligneMontants(facturesTable, 2, 3, 4);
        facturesTable.getColumnModel().getColumn(5).setCellRenderer(new StatutRenderer());
        facturesTable.getSelectionModel().addListSelectionListener(e -> majBoutons());
        JScrollPane liste = new JScrollPane(facturesTable);
        liste.setBorder(BorderFactory.createTitledBorder("Factures du patient"));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (gestion) {
            btnNouvelle = new JButton("Nouvelle facture");
            btnEncaisser = new JButton("Encaisser un paiement");
            btnAnnuler = new JButton("Annuler la facture");
            btnNouvelle.addActionListener(e -> nouvelleFacture());
            btnEncaisser.addActionListener(e -> encaisser());
            btnAnnuler.addActionListener(e -> annulerFacture());
            actions.add(btnNouvelle);
            actions.add(btnEncaisser);
            actions.add(btnAnnuler);
        } else {
            JLabel lecture = new JLabel("Lecture seule : la facturation est gérée par la secrétaire.");
            lecture.setForeground(Theme.TEXT_MUTED);
            actions.add(lecture);
        }
        JButton actualiser = new JButton("Actualiser");
        actualiser.addActionListener(e -> chargerSituation());
        actions.add(actualiser);
        JPanel bas = new JPanel(new BorderLayout());
        bas.add(actions, BorderLayout.NORTH);
        bas.add(messagePatient, BorderLayout.SOUTH);
        messagePatient.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        droite.add(haut, BorderLayout.NORTH);
        droite.add(liste, BorderLayout.CENTER);
        droite.add(bas, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, droite);
        split.setDividerLocation(360);
        split.setBorder(null);
        return split;
    }

    private JComponent ongletJour() {
        JPanel panneau = new JPanel(new BorderLayout(5, 8));
        panneau.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton veille = new JButton("<");
        JButton lendemain = new JButton(">");
        JButton aujourdhui = new JButton("Aujourd'hui");
        JButton afficher = new JButton("Afficher");
        navigation.add(new JLabel("Jour (jj/mm/aaaa) :"));
        navigation.add(veille);
        navigation.add(champDate);
        navigation.add(lendemain);
        navigation.add(afficher);
        navigation.add(aujourdhui);
        veille.addActionListener(e -> { jour = jour.minusDays(1); chargerJour(); });
        lendemain.addActionListener(e -> { jour = jour.plusDays(1); chargerJour(); });
        aujourdhui.addActionListener(e -> { jour = LocalDate.now(); chargerJour(); });
        afficher.addActionListener(e -> lireDateEtCharger());
        champDate.addActionListener(e -> lireDateEtCharger());

        JPanel cartes = new JPanel(new GridLayout(1, 4, 10, 10));
        cartes.add(carte("Total encaissé", jourTotal));
        cartes.add(carte(ModePaiement.ESPECES.getLibelle(), jourEspeces));
        cartes.add(carte(ModePaiement.CARTE.getLibelle(), jourCarte));
        cartes.add(carte(ModePaiement.VIREMENT.getLibelle(), jourVirement));
        JPanel haut = new JPanel(new BorderLayout(0, 8));
        haut.add(navigation, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        JTable paiementsTable = new JTable(paiementsModel);
        paiementsTable.setRowHeight(24);
        aligneMontants(paiementsTable, 4);
        JScrollPane liste = new JScrollPane(paiementsTable);
        liste.setBorder(BorderFactory.createTitledBorder("Paiements encaissés"));

        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(liste, BorderLayout.CENTER);
        panneau.add(messageJour, BorderLayout.SOUTH);
        return panneau;
    }

    // =================================================================
    // Chargements
    // =================================================================

    private void chargerPatients() {
        try {
            List<PatientSecretariatDTO> patients = controller.rechercherPatients(recherche.getText().trim());
            patientsModel.setRowCount(0);
            for (PatientSecretariatDTO p : patients) {
                patientsModel.addRow(new Object[]{p.getId(), p.getNom(),
                        p.getPrenom() + (p.isArchive() ? " (archivé)" : ""), p.getTelephone()});
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    private void chargerSituation() {
        Long patientId = patientSelectionne();
        if (patientId == null) {
            afficherSituation(null);
            return;
        }
        ResponseDTO<SituationFinanciereDTO> reponse = controller.situationFinanciere(patientId);
        afficherSituation(reponse.succes() ? reponse.data() : null);
        message(messagePatient, reponse);
    }

    private void afficherSituation(SituationFinanciereDTO s) {
        Long factureSelectionnee = factureSelectionnee();
        situation = s;
        facturesModel.setRowCount(0);
        if (s == null) {
            patientTitre.setText("Sélectionnez un patient");
            for (JLabel l : new JLabel[]{totalFacture, totalPaye, reste}) l.setText(formaterMAD(BigDecimal.ZERO));
            impayees.setText("0");
            messagePatient.setText(" ");
        } else {
            patientTitre.setText(s.getPrenom() + " " + s.getNom());
            totalFacture.setText(formaterMAD(s.getTotalFacture()));
            totalPaye.setText(formaterMAD(s.getTotalPaye()));
            totalPaye.setForeground(VERT);
            reste.setText(formaterMAD(s.getResteAPayer()));
            reste.setForeground(s.getResteAPayer().signum() > 0 ? Theme.ERROR : VERT);
            impayees.setText(String.valueOf(s.getNombreFacturesImpayees()));
            for (FactureDTO f : s.getFactures()) {
                facturesModel.addRow(new Object[]{f.getId(), f.getDateFacture().format(FORMAT_DATE),
                        formaterMAD(f.getMontantTotal()), formaterMAD(f.getMontantPaye()),
                        formaterMAD(f.getResteAPayer()), f.getStatut()});
            }
            // Garde la facture sélectionnée après un rechargement
            for (int row = 0; row < facturesModel.getRowCount(); row++) {
                if (facturesModel.getValueAt(row, 0).equals(factureSelectionnee)) {
                    facturesTable.setRowSelectionInterval(row, row);
                }
            }
        }
        majBoutons();
    }

    private void chargerJour() {
        champDate.setText(jour.format(FORMAT_DATE));
        ResponseDTO<CaisseJourDTO> reponse = controller.caisseDuJour(jour);
        paiementsModel.setRowCount(0);
        message(messageJour, reponse);
        if (!reponse.succes()) return;

        CaisseJourDTO c = reponse.data();
        jourTotal.setText(formaterMAD(c.getTotalEncaisse()));
        jourTotal.setForeground(VERT);
        jourEspeces.setText(formaterMAD(c.getTotalParMode().get(ModePaiement.ESPECES.name())));
        jourCarte.setText(formaterMAD(c.getTotalParMode().get(ModePaiement.CARTE.name())));
        jourVirement.setText(formaterMAD(c.getTotalParMode().get(ModePaiement.VIREMENT.name())));
        for (PaiementDTO p : c.getPaiements()) {
            paiementsModel.addRow(new Object[]{p.getId(), p.getFactureId(), p.getPatient(),
                    libelleMode(p.getModePaiement()), formaterMAD(p.getMontant())});
        }
    }

    private void lireDateEtCharger() {
        try {
            jour = LocalDate.parse(champDate.getText().trim(), FORMAT_DATE);
            chargerJour();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date invalide : utilisez le format jj/mm/aaaa.");
        }
    }

    // =================================================================
    // Actions (secrétaire)
    // =================================================================

    private void nouvelleFacture() {
        if (situation == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un patient.");
            return;
        }
        FactureFormDialog dialog = new FactureFormDialog(this, situation.getPatientId(),
                situation.getPrenom() + " " + situation.getNom());
        dialog.setVisible(true);
        if (!dialog.estValide()) return;
        ResponseDTO<FactureDTO> reponse = controller.creerFacture(dialog.getDemande());
        if (afficher(reponse)) {
            chargerSituation();
            selectionnerFacture(reponse.data().getId());
        }
    }

    private void encaisser() {
        FactureDTO facture = facture();
        if (facture == null) return;
        PaiementDialog dialog = new PaiementDialog(this, facture);
        dialog.setVisible(true);
        if (!dialog.estValide()) return;
        if (afficher(controller.encaisser(dialog.getDemande()))) {
            chargerSituation();
            chargerJour();
        }
    }

    private void annulerFacture() {
        FactureDTO facture = facture();
        if (facture == null) return;
        if (JOptionPane.showConfirmDialog(this,
                "Annuler la facture n° " + facture.getId() + " (" + formaterMAD(facture.getMontantTotal()) + ") ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        if (afficher(controller.annulerFacture(facture.getId()))) {
            chargerSituation();
        }
    }

    private void majBoutons() {
        if (!gestion) return;
        FactureDTO f = factureCourante();
        boolean ouverte = f != null && "EN_ATTENTE".equals(f.getStatut()) && f.getResteAPayer().signum() > 0;
        btnNouvelle.setEnabled(situation != null);
        btnEncaisser.setEnabled(ouverte);
        btnAnnuler.setEnabled(f != null && !"ANNULEE".equals(f.getStatut()) && f.getMontantPaye().signum() == 0);
    }

    // =================================================================
    // Utilitaires
    // =================================================================

    private Long patientSelectionne() {
        int row = patientsTable.getSelectedRow();
        return row == -1 ? null
                : ((Number) patientsModel.getValueAt(patientsTable.convertRowIndexToModel(row), 0)).longValue();
    }

    private Long factureSelectionnee() {
        int row = facturesTable.getSelectedRow();
        return row == -1 ? null
                : ((Number) facturesModel.getValueAt(facturesTable.convertRowIndexToModel(row), 0)).longValue();
    }

    private FactureDTO factureCourante() {
        Long id = factureSelectionnee();
        if (id == null || situation == null) return null;
        return situation.getFactures().stream().filter(f -> f.getId().equals(id)).findFirst().orElse(null);
    }

    private FactureDTO facture() {
        FactureDTO f = factureCourante();
        if (f == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une facture.");
        }
        return f;
    }

    private void selectionnerFacture(Long id) {
        for (int row = 0; row < facturesModel.getRowCount(); row++) {
            if (facturesModel.getValueAt(row, 0).equals(id)) {
                facturesTable.setRowSelectionInterval(row, row);
                return;
            }
        }
    }

    private boolean afficher(ResponseDTO<?> reponse) {
        JOptionPane.showMessageDialog(this, reponse.message(),
                reponse.succes() ? "Succès" : "Échec",
                reponse.succes() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        return reponse.succes();
    }

    private static void message(JLabel label, ResponseDTO<?> reponse) {
        label.setText(reponse.message() == null ? " " : reponse.message());
        label.setForeground(reponse.succes() ? Color.DARK_GRAY : Theme.ERROR);
    }

    private void erreur(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private static String libelleMode(String mode) {
        try {
            return ModePaiement.valueOf(mode).getLibelle();
        } catch (IllegalArgumentException | NullPointerException e) {
            return mode;
        }
    }

    private static DefaultTableModel tableModel(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static void aligneMontants(JTable table, int... colonnes) {
        DefaultTableCellRenderer droite = new DefaultTableCellRenderer();
        droite.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : colonnes) table.getColumnModel().getColumn(c).setCellRenderer(droite);
    }

    private static JLabel valeur() {
        JLabel label = new JLabel(formaterMAD(BigDecimal.ZERO));
        label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
        label.setForeground(Theme.TEAL_DARK);
        return label;
    }

    private static JPanel carte(String titre, JLabel valeur) {
        JPanel carte = new JPanel(new GridLayout(2, 1));
        carte.setBackground(Color.WHITE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.CARD_BORDER, 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        JLabel libelle = new JLabel(titre);
        libelle.setForeground(Theme.TEXT_MUTED);
        carte.add(libelle);
        carte.add(valeur);
        return carte;
    }

    /** Statut de facture lisible et coloré. */
    private static final class StatutRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String statut = String.valueOf(value);
            String libelle = switch (statut) {
                case "EN_ATTENTE" -> "En attente";
                case "PAYEE" -> "Payée";
                case "ANNULEE" -> "Annulée";
                default -> statut;
            };
            super.getTableCellRendererComponent(table, libelle, isSelected, hasFocus, row, column);
            if (!isSelected) {
                setForeground(switch (statut) {
                    case "PAYEE" -> VERT;
                    case "ANNULEE" -> Theme.TEXT_MUTED;
                    default -> Theme.ERROR;
                });
            }
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    }
}
