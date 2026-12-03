package ma.dental_ops.ui.view;

import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.RendezVousDTO;
import ma.dental_ops.dto.RendezVousDuJour;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.service.implementation.RendezVousServiceImpl;
import ma.dental_ops.ui.controller.RendezVousController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.function.Function;

/** US-05 : agenda d'une journée, planification sans chevauchement, déplacement, confirmation, annulation. */
public class RendezVousView extends JFrame {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RendezVousController controller;
    private final JTextField champDate = new JTextField(10);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID RDV", "Heure", "Fin", "Patient", "Statut"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private LocalDate jour = LocalDate.now();

    public RendezVousView(RendezVousController controller) {
        this.controller = controller;
        setTitle("DentalSoft - Rendez-vous");
        setSize(900, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construire();
        charger();
    }

    private void construire() {
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton veille = new JButton("<");
        JButton lendemain = new JButton(">");
        JButton aujourdhui = new JButton("Aujourd'hui");
        JButton afficher = new JButton("Afficher");
        haut.add(new JLabel("Jour (jj/mm/aaaa) :"));
        haut.add(veille);
        haut.add(champDate);
        haut.add(lendemain);
        haut.add(afficher);
        haut.add(aujourdhui);
        veille.addActionListener(e -> { jour = jour.minusDays(1); charger(); });
        lendemain.addActionListener(e -> { jour = jour.plusDays(1); charger(); });
        aujourdhui.addActionListener(e -> { jour = LocalDate.now(); charger(); });
        afficher.addActionListener(e -> lireDateEtCharger());
        champDate.addActionListener(e -> lireDateEtCharger());
        add(haut, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton nouveau = new JButton("Nouveau rendez-vous");
        JButton deplacer = new JButton("Déplacer");
        JButton confirmer = new JButton("Confirmer");
        JButton annuler = new JButton("Annuler le RDV");
        nouveau.addActionListener(e -> planifier());
        deplacer.addActionListener(e -> deplacer());
        confirmer.addActionListener(e -> agirSurSelection(controller::confirmer));
        annuler.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Annuler ce rendez-vous ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                agirSurSelection(controller::annuler);
            }
        });
        actions.add(nouveau);
        actions.add(deplacer);
        actions.add(confirmer);
        actions.add(annuler);
        actions.add(new JLabel("   Durée d'un RDV : " + RendezVousServiceImpl.DUREE_MINUTES + " min"));
        add(actions, BorderLayout.SOUTH);
    }

    private void lireDateEtCharger() {
        try {
            jour = LocalDate.parse(champDate.getText().trim(), FORMAT_DATE);
            charger();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date invalide. Format attendu : jj/mm/aaaa");
        }
    }

    private void charger() {
        champDate.setText(jour.format(FORMAT_DATE));
        try {
            model.setRowCount(0);
            for (RendezVousDuJour rdv : controller.agenda(jour)) {
                model.addRow(new Object[]{rdv.rendezVousId(), rdv.heure(),
                        rdv.heure().plusMinutes(RendezVousServiceImpl.DUREE_MINUTES),
                        rdv.prenom() + " " + rdv.nom(), rdv.statut()});
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    // --- Nouveau RDV : choix du patient puis du créneau ---
    private void planifier() {
        String terme = JOptionPane.showInputDialog(this, "Rechercher le patient (nom ou téléphone) :");
        if (terme == null) return;
        try {
            java.util.List<PatientSecretariatDTO> patients = controller.rechercherPatientsActifs(terme);
            if (patients.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Aucun patient actif trouvé pour « " + terme + " ».");
                return;
            }
            JComboBox<PatientItem> choixPatient = new JComboBox<>();
            patients.forEach(p -> choixPatient.addItem(new PatientItem(p)));

            Creneau creneau = demanderCreneau("Nouveau rendez-vous", choixPatient);
            if (creneau == null) return;

            PatientItem patient = (PatientItem) choixPatient.getSelectedItem();
            if (afficher(controller.planifier(patient.patient().getId(), creneau.date(), creneau.heure()))) {
                jour = creneau.date();
                charger();
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    private void deplacer() {
        Long id = idSelectionne();
        if (id == null) return;
        Creneau creneau = demanderCreneau("Déplacer le rendez-vous n° " + id, null);
        if (creneau == null) return;
        try {
            if (afficher(controller.deplacer(id, creneau.date(), creneau.heure()))) {
                jour = creneau.date();
                charger();
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    private void agirSurSelection(Function<Long, ResponseDTO<RendezVousDTO>> action) {
        Long id = idSelectionne();
        if (id == null) return;
        try {
            if (afficher(action.apply(id))) {
                charger();
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    /** Demande une date et une heure (créneaux de 30 min) ; renvoie null si annulé. */
    private Creneau demanderCreneau(String titre, JComponent champPatient) {
        JTextField date = new JTextField(jour.format(FORMAT_DATE), 10);
        JComboBox<LocalTime> heure = new JComboBox<>();
        for (LocalTime h = RendezVousServiceImpl.OUVERTURE; !h.isAfter(RendezVousServiceImpl.DERNIER_CRENEAU);
             h = h.plusMinutes(RendezVousServiceImpl.DUREE_MINUTES)) {
            heure.addItem(h);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        if (champPatient != null) {
            panel.add(new JLabel("Patient :"));
            panel.add(champPatient);
        }
        panel.add(new JLabel("Date (jj/mm/aaaa) :"));
        panel.add(date);
        panel.add(new JLabel("Heure :"));
        panel.add(heure);

        while (true) {
            int choix = JOptionPane.showConfirmDialog(this, panel, titre, JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (choix != JOptionPane.OK_OPTION) return null;
            try {
                return new Creneau(LocalDate.parse(date.getText().trim(), FORMAT_DATE),
                        (LocalTime) heure.getSelectedItem());
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Date invalide. Format attendu : jj/mm/aaaa");
            }
        }
    }

    private Long idSelectionne() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un rendez-vous.");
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
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private record Creneau(LocalDate date, LocalTime heure) { }

    private record PatientItem(PatientSecretariatDTO patient) {
        @Override public String toString() {
            String tel = patient.getTelephone() == null ? "" : " - " + patient.getTelephone();
            return patient.getPrenom() + " " + patient.getNom() + tel;
        }
    }
}
