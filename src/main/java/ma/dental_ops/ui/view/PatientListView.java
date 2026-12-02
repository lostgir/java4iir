package ma.dental_ops.ui.view;

import ma.dental_ops.common.enums.Droit;
import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.DossierMedecinDTO;
import ma.dental_ops.dto.PageResult;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.dto.SituationFinanciereDTO;
import ma.dental_ops.ui.controller.CaisseController;
import ma.dental_ops.ui.controller.PatientController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientListView extends JFrame {
    private static final int PAGE_SIZE = 25;
    private final PatientController controller;
    private final CaisseController caisseController;
    private final JTextField recherche = new JTextField(24);
    private final JLabel pagination = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nom", "Prénom", "Téléphone", "Email", "Archivé"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JButton precedent = new JButton("Précédent");
    private final JButton suivant = new JButton("Suivant");
    private int page;
    private int totalPages;

    public PatientListView(PatientController controller) {
        this(controller, null);
    }

    public PatientListView(PatientController controller, CaisseController caisseController) {
        this.controller = controller;
        this.caisseController = caisseController;
        setTitle("DentalSoft - Patients");
        setSize(1000, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construire();
        chargerPage();
    }

    private void construire() {
        // --- Zone de recherche ---
        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton chercher = new JButton("Rechercher");
        filtres.add(new JLabel("Nom, téléphone ou n° dossier :"));
        filtres.add(recherche);
        filtres.add(chercher);
        chercher.addActionListener(e -> { page = 0; chargerPage(); });
        recherche.addActionListener(e -> { page = 0; chargerPage(); });
        add(filtres, BorderLayout.NORTH);

        // --- Tableau ---
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Actions (T13 / US-02 / US-03) ---
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNouveau = new JButton("Nouveau patient");
        JButton btnModifier = new JButton("Modifier");
        JButton btnArchiver = new JButton("Archiver / Désarchiver");
        btnNouveau.addActionListener(e -> creerPatient());
        btnModifier.addActionListener(e -> modifierPatient());
        btnArchiver.addActionListener(e -> archiverPatient());
        actions.add(btnNouveau);
        actions.add(btnModifier);
        actions.add(btnArchiver);
        // Le dossier médical est réservé au médecin (§1.4)
        if (Session.getInstance().peut(Droit.GERER_DOSSIER_MEDICAL)) {
            JButton btnDossier = new JButton("Ouvrir le dossier");
            btnDossier.addActionListener(e -> ouvrirDossier());
            actions.add(btnDossier);
        }
        // Caisse : situation financière (secrétaire et médecin, en lecture)
        if (caisseController != null && Session.getInstance().peut(Droit.CONSULTER_FINANCES)) {
            JButton btnFinances = new JButton("Situation financière");
            btnFinances.addActionListener(e -> ouvrirSituationFinanciere());
            actions.add(btnFinances);
        }

        // --- Navigation ---
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        navigation.add(precedent);
        navigation.add(pagination);
        navigation.add(suivant);
        precedent.addActionListener(e -> { if (page > 0) { page--; chargerPage(); } });
        suivant.addActionListener(e -> { if (page + 1 < totalPages) { page++; chargerPage(); } });

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(actions, BorderLayout.WEST);
        bas.add(navigation, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    private void chargerPage() {
        try {
            PageResult<PatientSecretariatDTO> result = controller.rechercher(recherche.getText(), page, PAGE_SIZE);
            model.setRowCount(0);
            for (PatientSecretariatDTO p : result.items()) {
                model.addRow(new Object[]{p.getId(), p.getNom(), p.getPrenom(), p.getTelephone(), p.getEmail(), p.isArchive() ? "Oui" : "Non"});
            }
            totalPages = result.totalPages();
            pagination.setText(result.totalItems() + " patient(s) · page " + (totalPages == 0 ? 0 : page + 1) + " / " + totalPages);
            precedent.setEnabled(page > 0);
            suivant.setEnabled(page + 1 < totalPages);
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    // --- US-02 : création du patient et de son dossier médical ---
    private void creerPatient() {
        try {
            List<Utilisateur> medecins = controller.listerMedecins();
            Utilisateur connecte = Session.getInstance().getUtilisateurConnecte();
            Long parDefaut = connecte == null ? null : connecte.getIdUtilisateur();
            PatientFormDialog dialog = new PatientFormDialog(this, medecins, parDefaut);
            dialog.setVisible(true);
            if (!dialog.estValide()) return;

            ResponseDTO<PatientSecretariatDTO> reponse = controller.creer(dialog.getDemande());
            if (!afficher(reponse)) return;
            recherche.setText(reponse.data().getNom());
            page = 0;
            chargerPage();
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    // --- T13 : modification ---
    private void modifierPatient() {
        Long id = idSelectionne();
        if (id == null) return;
        try {
            PatientSecretariatDTO patient = controller.getPatient(id);
            if (patient.isArchive()) {
                JOptionPane.showMessageDialog(this, "Ce patient est archivé. Désarchivez-le avant de le modifier.");
                return;
            }
            PatientFormDialog dialog = new PatientFormDialog(this, patient);
            dialog.setVisible(true);
            if (!dialog.estValide()) return;

            if (afficher(controller.modifier(dialog.getDemande()))) {
                chargerPage();
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    // --- US-03 : archivage ---
    private void archiverPatient() {
        Long id = idSelectionne();
        if (id == null) return;
        try {
            PatientSecretariatDTO patient = controller.getPatient(id);
            boolean archiver = !patient.isArchive();
            String question = (archiver ? "Archiver" : "Désarchiver") + " le patient "
                    + patient.getPrenom() + " " + patient.getNom() + " ?";
            if (JOptionPane.showConfirmDialog(this, question, "Confirmation",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            if (afficher(controller.archiver(id, archiver))) {
                chargerPage();
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    private void ouvrirDossier() {
        Long id = idSelectionne();
        if (id == null) return;
        try {
            DossierMedecinDTO d = controller.getDossier(id);
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            String texte = "Patient : " + d.getPrenom() + " " + d.getNom()
                    + "\nDossier n° : " + d.getDossierId()
                    + "\nCréé le : " + (d.getDateCreationDossier() == null ? "-" : d.getDateCreationDossier().format(format))
                    + "\nMédecin référent (id) : " + d.getMedecinReferentId();
            JOptionPane.showMessageDialog(this, texte, "Dossier médical", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    private void ouvrirSituationFinanciere() {
        Long id = idSelectionne();
        if (id == null) return;
        try {
            ResponseDTO<SituationFinanciereDTO> reponse = caisseController.situationFinanciere(id);
            if (!reponse.succes()) {
                afficher(reponse);
                return;
            }
            String patient = reponse.data().getPrenom() + " " + reponse.data().getNom();
            new SituationFinanciereView(this, patient, () -> caisseController.situationFinanciere(id))
                    .setVisible(true);
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    private Long idSelectionne() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un patient.");
            return null;
        }
        return ((Number) model.getValueAt(table.convertRowIndexToModel(row), 0)).longValue();
    }

    /** Affiche le message de la réponse du service ; renvoie true en cas de succès. */
    private boolean afficher(ResponseDTO<?> reponse) {
        JOptionPane.showMessageDialog(this, reponse.message(),
                reponse.succes() ? "Succès" : "Échec",
                reponse.succes() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        return reponse.succes();
    }

    private void erreur(RuntimeException ex) {
        String message = ex.getMessage();
        if (ex.getCause() != null && ex.getCause().getMessage() != null) {
            message += "\n" + ex.getCause().getMessage();
        }
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
