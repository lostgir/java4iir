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
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import static ma.dental_ops.service.implementation.CaisseServiceImpl.formaterMAD;

/**
 * E-03 / E-06 — Caisse (aux couleurs de la charte, chap. 3.2) :
 * <ul>
 *   <li>onglet « Factures patient » : situation financière (BF-31) et encaissement des factures validées ;</li>
 *   <li>onglet « Encaissements du jour » : total encaissé par mode de paiement et détail.</li>
 * </ul>
 * Les factures sont générées, validées et annulées dans l'écran Facturation (FacturationService) :
 * le bouton « Facturation » l'ouvre. La secrétaire encaisse (G) ; le médecin consulte (C).
 */
public class CaisseView extends JFrame {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final int COL_ID = 0;

    private final CaisseController controller;
    private final Runnable ouvrirFacturation;
    private final boolean gestion = Session.getInstance().peut(Droit.GERER_FINANCES);

    // --- Onglet Factures patient ---
    private final JTextField recherche = Charte.champ(new JTextField(14));
    private final DefaultTableModel patientsModel = tableModel("ID", "Nom", "Prénom", "Téléphone");
    private final JTable patientsTable = new JTable(patientsModel);
    private final JLabel patientTitre = new JLabel("Sélectionnez un patient");
    private final JLabel totalFacture = new JLabel();
    private final JLabel totalPaye = new JLabel();
    private final JLabel reste = new JLabel();
    private final JLabel impayees = new JLabel();
    // La colonne 0 (id technique) est masquée : on affiche le numéro de facture
    private final DefaultTableModel facturesModel =
            tableModel("id", "N° facture", "Date", "Montant", "Réglé", "Reste", "Statut");
    private final JTable facturesTable = new JTable(facturesModel);
    private final JLabel messagePatient = new JLabel(" ");
    private SituationFinanciereDTO situation;
    private JButton btnEncaisser;

    // --- Onglet Encaissements du jour ---
    private final JTextField champDate = Charte.champ(new JTextField(9));
    private final JLabel libelleJour = new JLabel();
    private final JLabel jourTotal = new JLabel();
    private final JLabel jourEspeces = new JLabel();
    private final JLabel jourCarte = new JLabel();
    private final JLabel jourVirement = new JLabel();
    private final DefaultTableModel paiementsModel =
            tableModel("N° paiement", "Facture", "Patient", "Mode", "Montant");
    private final JLabel messageJour = new JLabel(" ");
    private LocalDate jour = LocalDate.now();

    public CaisseView(CaisseController controller) {
        this(controller, null);
    }

    /** @param ouvrirFacturation ouvre l'écran Facturation (null : bouton masqué) */
    public CaisseView(CaisseController controller, Runnable ouvrirFacturation) {
        this.controller = controller;
        this.ouvrirFacturation = ouvrirFacturation;
        setTitle("DentalSoft - Caisse");
        setSize(1180, 700);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel zone = Charte.zoneTravail();
        zone.add(entete(), BorderLayout.NORTH);

        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(Charte.POLICE_GRAS);
        onglets.addTab("Factures patient", ongletFactures());
        onglets.addTab("Encaissements du jour", ongletJour());
        onglets.addChangeListener(e -> { if (onglets.getSelectedIndex() == 1) chargerJour(); });
        zone.add(onglets, BorderLayout.CENTER);
        setContentPane(zone);

        chargerPatients();
        afficherSituation(null);
        chargerJour();
    }

    // =================================================================
    // Construction
    // =================================================================

    private JComponent entete() {
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(Charte.enTete("Caisse", gestion
                ? "Encaissement des factures validées et suivi des paiements"
                : "Consultation de la facturation (lecture seule)"), BorderLayout.CENTER);
        if (ouvrirFacturation != null) {
            JButton facturation = Charte.boutonSecondaire("Facturation");
            facturation.setToolTipText("Générer, valider ou annuler une facture");
            facturation.addActionListener(e -> ouvrirFacturation.run());
            JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
            droite.setOpaque(false);
            droite.add(facturation);
            entete.add(droite, BorderLayout.EAST);
        }
        return entete;
    }

    private JComponent ongletFactures() {
        // Gauche : recherche + liste des patients
        JPanel gauche = new JPanel(new BorderLayout(0, 8));
        gauche.setOpaque(false);
        gauche.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 8));
        JButton chercher = Charte.boutonSecondaire("Rechercher");
        chercher.addActionListener(e -> chargerPatients());
        recherche.addActionListener(e -> chargerPatients());
        recherche.setToolTipText("Nom ou téléphone");
        JPanel barre = new JPanel(new BorderLayout(6, 4));
        barre.setOpaque(false);
        barre.add(Charte.libelle("Patient (nom ou téléphone)"), BorderLayout.NORTH);
        barre.add(recherche, BorderLayout.CENTER);
        barre.add(chercher, BorderLayout.EAST);
        patientsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listePatients = Charte.tableau(patientsTable);
        patientsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        patientsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) chargerSituation();
        });
        gauche.add(barre, BorderLayout.NORTH);
        gauche.add(listePatients, BorderLayout.CENTER);

        // Droite : situation financière + factures + encaissement
        JPanel droite = new JPanel(new BorderLayout(0, 12));
        droite.setOpaque(false);
        droite.setBorder(BorderFactory.createEmptyBorder(12, 8, 0, 0));
        patientTitre.setFont(Charte.POLICE_TITRE.deriveFont(18f));
        patientTitre.setForeground(Charte.BLEU_PETROLE);

        JPanel cartes = new JPanel(new GridLayout(1, 4, 10, 0));
        cartes.setOpaque(false);
        cartes.add(Charte.carteIndicateur("Total facturé", totalFacture, Charte.BLEU_PETROLE));
        cartes.add(Charte.carteIndicateur("Total réglé", totalPaye, Charte.VERT));
        cartes.add(Charte.carteIndicateur("Reste à régler", reste, Charte.ROUGE));
        cartes.add(Charte.carteIndicateur("Factures impayées", impayees, Charte.ORANGE));
        JPanel haut = new JPanel(new BorderLayout(0, 10));
        haut.setOpaque(false);
        haut.add(patientTitre, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        facturesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listeFactures = Charte.tableau(facturesTable);
        Charte.alignerADroite(facturesTable, 3, 4, 5);
        Charte.badgeStatut(facturesTable, 6);
        facturesTable.removeColumn(facturesTable.getColumnModel().getColumn(COL_ID));
        facturesTable.getSelectionModel().addListSelectionListener(e -> majBoutons());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        if (gestion) {
            btnEncaisser = Charte.boutonPrincipal("Encaisser un paiement");
            btnEncaisser.addActionListener(e -> encaisser());
            actions.add(btnEncaisser);
        } else {
            JLabel lecture = Charte.libelle("Lecture seule : les encaissements sont faits par la secrétaire.");
            lecture.setForeground(Charte.TEXTE_SECONDAIRE);
            actions.add(lecture);
        }
        JButton actualiser = Charte.boutonSecondaire("Actualiser");
        actualiser.addActionListener(e -> chargerSituation());
        actions.add(actualiser);
        messagePatient.setFont(Charte.POLICE);
        JPanel bas = new JPanel(new BorderLayout(0, 6));
        bas.setOpaque(false);
        bas.add(actions, BorderLayout.NORTH);
        bas.add(messagePatient, BorderLayout.SOUTH);

        droite.add(haut, BorderLayout.NORTH);
        droite.add(listeFactures, BorderLayout.CENTER);
        droite.add(bas, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, droite);
        split.setDividerLocation(360);
        split.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        split.setBackground(Charte.FOND); // fond de la charte au lieu du bleu Swing par défaut
        return split;
    }

    private JComponent ongletJour() {
        JPanel panneau = new JPanel(new BorderLayout(0, 12));
        panneau.setBackground(Charte.FOND);
        panneau.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));

        JButton veille = Charte.boutonSecondaire("<");
        JButton lendemain = Charte.boutonSecondaire(">");
        JButton aujourdhui = Charte.boutonSecondaire("Aujourd'hui");
        JButton afficher = Charte.boutonSecondaire("Afficher");
        veille.addActionListener(e -> { jour = jour.minusDays(1); chargerJour(); });
        lendemain.addActionListener(e -> { jour = jour.plusDays(1); chargerJour(); });
        aujourdhui.addActionListener(e -> { jour = LocalDate.now(); chargerJour(); });
        afficher.addActionListener(e -> lireDateEtCharger());
        champDate.addActionListener(e -> lireDateEtCharger());
        libelleJour.setFont(Charte.POLICE_TITRE.deriveFont(17f));
        libelleJour.setForeground(Charte.BLEU_PETROLE);
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        navigation.setOpaque(false);
        navigation.add(veille);
        navigation.add(libelleJour);
        navigation.add(lendemain);
        navigation.add(Box.createHorizontalStrut(12));
        navigation.add(aujourdhui);
        navigation.add(Box.createHorizontalStrut(12));
        navigation.add(Charte.libelle("Aller au"));
        navigation.add(champDate);
        navigation.add(afficher);

        JPanel cartes = new JPanel(new GridLayout(1, 4, 10, 0));
        cartes.setOpaque(false);
        cartes.add(Charte.carteIndicateur("Total encaissé", jourTotal, Charte.VERT));
        cartes.add(Charte.carteIndicateur(ModePaiement.ESPECES.getLibelle(), jourEspeces, Charte.BLEU_PETROLE));
        cartes.add(Charte.carteIndicateur(ModePaiement.CARTE.getLibelle(), jourCarte, Charte.BLEU_PETROLE));
        cartes.add(Charte.carteIndicateur(ModePaiement.VIREMENT.getLibelle(), jourVirement, Charte.BLEU_PETROLE));
        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);
        haut.add(navigation, BorderLayout.NORTH);
        haut.add(cartes, BorderLayout.CENTER);

        JTable paiementsTable = new JTable(paiementsModel);
        JScrollPane liste = Charte.tableau(paiementsTable);
        Charte.alignerADroite(paiementsTable, 4);
        messageJour.setFont(Charte.POLICE);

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
            reste.setText(formaterMAD(s.getResteAPayer()));
            reste.setForeground(s.getResteAPayer().signum() > 0 ? Charte.ROUGE : Charte.VERT);
            impayees.setText(String.valueOf(s.getNombreFacturesImpayees()));
            for (FactureDTO f : s.getFactures()) {
                facturesModel.addRow(new Object[]{f.getId(), numero(f), f.getDateFacture().format(FORMAT_DATE),
                        formaterMAD(f.getMontantTotal()), formaterMAD(f.getMontantPaye()),
                        formaterMAD(f.getResteAPayer()), f.getStatut()});
            }
            selectionnerFacture(factureSelectionnee); // garde la facture choisie après un rechargement
        }
        majBoutons();
    }

    private void chargerJour() {
        champDate.setText(jour.format(FORMAT_DATE));
        libelleJour.setText(jour.format(FORMAT_DATE) + (jour.equals(LocalDate.now()) ? "  (aujourd'hui)" : ""));
        ResponseDTO<CaisseJourDTO> reponse = controller.caisseDuJour(jour);
        paiementsModel.setRowCount(0);
        message(messageJour, reponse);
        if (!reponse.succes()) return;

        CaisseJourDTO c = reponse.data();
        jourTotal.setText(formaterMAD(c.getTotalEncaisse()));
        jourEspeces.setText(formaterMAD(c.getTotalParMode().get(ModePaiement.ESPECES.name())));
        jourCarte.setText(formaterMAD(c.getTotalParMode().get(ModePaiement.CARTE.name())));
        jourVirement.setText(formaterMAD(c.getTotalParMode().get(ModePaiement.VIREMENT.name())));
        for (PaiementDTO p : c.getPaiements()) {
            paiementsModel.addRow(new Object[]{p.getId(),
                    p.getNumeroFacture() != null ? p.getNumeroFacture() : "n° " + p.getFactureId(),
                    p.getPatient(), libelleMode(p.getModePaiement()), formaterMAD(p.getMontant())});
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
    // Encaissement (secrétaire)
    // =================================================================

    private void encaisser() {
        FactureDTO facture = factureCourante();
        if (facture == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une facture.");
            return;
        }
        if (!"VALIDEE".equals(facture.getStatut())) {
            JOptionPane.showMessageDialog(this, "Seule une facture validée peut être encaissée.\n"
                    + "Validez-la d'abord dans l'écran Facturation.", "Facture non validée",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        PaiementDialog dialog = new PaiementDialog(this, facture);
        dialog.setVisible(true);
        if (!dialog.estValide()) return;
        if (afficher(controller.encaisser(dialog.getDemande()))) {
            chargerSituation();
            chargerJour();
        }
    }

    private void majBoutons() {
        if (btnEncaisser == null) return;
        FactureDTO f = factureCourante();
        btnEncaisser.setEnabled(f != null && "VALIDEE".equals(f.getStatut()) && f.getResteAPayer().signum() > 0);
        btnEncaisser.setToolTipText(f != null && "EN_ATTENTE".equals(f.getStatut())
                ? "Facture à valider d'abord dans l'écran Facturation" : null);
    }

    // =================================================================
    // Utilitaires
    // =================================================================

    private static String numero(FactureDTO f) {
        return f.getNumero() != null ? f.getNumero() : "n° " + f.getId();
    }

    private Long patientSelectionne() {
        int row = patientsTable.getSelectedRow();
        return row == -1 ? null
                : ((Number) patientsModel.getValueAt(patientsTable.convertRowIndexToModel(row), 0)).longValue();
    }

    private Long factureSelectionnee() {
        int row = facturesTable.getSelectedRow();
        return row == -1 ? null
                : ((Number) facturesModel.getValueAt(facturesTable.convertRowIndexToModel(row), COL_ID)).longValue();
    }

    private FactureDTO factureCourante() {
        Long id = factureSelectionnee();
        if (id == null || situation == null) return null;
        return situation.getFactures().stream().filter(f -> f.getId().equals(id)).findFirst().orElse(null);
    }

    private void selectionnerFacture(Long id) {
        if (id == null) return;
        for (int row = 0; row < facturesModel.getRowCount(); row++) {
            if (facturesModel.getValueAt(row, COL_ID).equals(id)) {
                int vue = facturesTable.convertRowIndexToView(row);
                facturesTable.setRowSelectionInterval(vue, vue);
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
        label.setForeground(reponse.succes() ? Charte.TEXTE_SECONDAIRE : Charte.ROUGE);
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
}
