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
import java.util.List;
import java.util.function.Function;

/** US-05 : agenda d'une journée, planification sans chevauchement, déplacement, confirmation, annulation. */
public class RendezVousView extends JFrame {
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final RendezVousController controller;
    private static final DateTimeFormatter FORMAT_JOUR =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", java.util.Locale.FRANCE);

    private final JTextField champDate = Charte.champ(new JTextField(9));
    private final JLabel libelleJour = new JLabel();
    private final JLabel compteur = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"N° RDV", "Début", "Fin", "Patient", "Statut"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private LocalDate jour = LocalDate.now();

    public RendezVousView(RendezVousController controller) {
        this.controller = controller;
        setTitle("DentalSoft - Rendez-vous");
        setSize(980, 620);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construire();
        charger();
    }

    private void construire() {
        JPanel zone = Charte.zoneTravail();

        // --- En-tête : titre + bouton principal (maquette E-08) ---
        JButton nouveau = Charte.boutonPrincipal("+  Nouveau rendez-vous");
        nouveau.addActionListener(e -> planifier());
        JPanel entete = new JPanel(new BorderLayout());
        entete.setOpaque(false);
        entete.add(Charte.enTete("Rendez-vous",
                "Agenda du jour · créneaux de " + RendezVousServiceImpl.DUREE_MINUTES
                        + " min, sans chevauchement"), BorderLayout.CENTER);
        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        droite.setOpaque(false);
        droite.add(nouveau);
        entete.add(droite, BorderLayout.EAST);

        // --- Navigation par jour ---
        JButton veille = Charte.boutonSecondaire("<");
        JButton lendemain = Charte.boutonSecondaire(">");
        JButton aujourdhui = Charte.boutonSecondaire("Aujourd'hui");
        JButton afficher = Charte.boutonSecondaire("Afficher");
        veille.setToolTipText("Jour précédent");
        lendemain.setToolTipText("Jour suivant");
        veille.addActionListener(e -> { jour = jour.minusDays(1); charger(); });
        lendemain.addActionListener(e -> { jour = jour.plusDays(1); charger(); });
        aujourdhui.addActionListener(e -> { jour = LocalDate.now(); charger(); });
        afficher.addActionListener(e -> lireDateEtCharger());
        champDate.addActionListener(e -> lireDateEtCharger());
        champDate.setToolTipText("jj/mm/aaaa");
        libelleJour.setFont(Charte.POLICE_TITRE.deriveFont(17f));
        libelleJour.setForeground(Charte.BLEU_PETROLE);
        compteur.setFont(Charte.POLICE);
        compteur.setForeground(Charte.TEXTE_SECONDAIRE);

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

        JPanel haut = new JPanel(new BorderLayout(0, 12));
        haut.setOpaque(false);
        haut.add(entete, BorderLayout.NORTH);
        haut.add(navigation, BorderLayout.CENTER);
        zone.add(haut, BorderLayout.NORTH);

        // --- Agenda du jour ---
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane agenda = Charte.tableau(table);
        Charte.badgeStatut(table, 4);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setMaxWidth(90);
        table.getColumnModel().getColumn(2).setMaxWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setMaxWidth(170);
        zone.add(agenda, BorderLayout.CENTER);

        // --- Actions sur le RDV sélectionné + légende ---
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton deplacer = Charte.boutonSecondaire("Déplacer");
        JButton confirmer = Charte.boutonSecondaire("Confirmer");
        JButton annuler = Charte.boutonSecondaire("Annuler le RDV");
        annuler.setForeground(Charte.ROUGE);
        deplacer.addActionListener(e -> deplacer());
        confirmer.addActionListener(e -> agirSurSelection(controller::confirmer));
        annuler.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Annuler ce rendez-vous ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                agirSurSelection(controller::annuler);
            }
        });
        actions.add(Charte.libelle("Rendez-vous sélectionné :"));
        actions.add(deplacer);
        actions.add(confirmer);
        actions.add(annuler);

        JPanel legende = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        legende.setOpaque(false);
        legende.add(compteur);
        legende.add(pastille("Planifié", Charte.ORANGE));
        legende.add(pastille("Confirmé", Charte.VERT));
        legende.add(pastille("Annulé / absent", Charte.ROUGE));

        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(actions, BorderLayout.WEST);
        bas.add(legende, BorderLayout.EAST);
        zone.add(bas, BorderLayout.SOUTH);

        setContentPane(zone);
    }

    /** Élément de légende : rond coloré + libellé. */
    private static JLabel pastille(String texte, Color couleur) {
        JLabel l = new JLabel(String.format("<html><span style='color:#%06X'>&#9679;</span>&nbsp;%s</html>",
                couleur.getRGB() & 0xFFFFFF, texte));
        l.setFont(Charte.POLICE);
        l.setForeground(Charte.TEXTE);
        return l;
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
        String texteJour = jour.format(FORMAT_JOUR);
        libelleJour.setText(Character.toUpperCase(texteJour.charAt(0)) + texteJour.substring(1)
                + (jour.equals(LocalDate.now()) ? "  (aujourd'hui)" : ""));
        try {
            model.setRowCount(0);
            List<RendezVousDuJour> agenda = controller.agenda(jour);
            for (RendezVousDuJour rdv : agenda) {
                model.addRow(new Object[]{rdv.rendezVousId(), rdv.heure(),
                        rdv.heure().plusMinutes(RendezVousServiceImpl.DUREE_MINUTES),
                        rdv.prenom() + " " + rdv.nom(), rdv.statut()});
            }
            compteur.setText(agenda.size() + " rendez-vous");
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
        JTextField date = Charte.champ(new JTextField(jour.format(FORMAT_DATE), 10));
        JComboBox<LocalTime> heure = Charte.champ(new JComboBox<>());
        if (champPatient != null) Charte.champ(champPatient);
        for (LocalTime h = RendezVousServiceImpl.OUVERTURE; !h.isAfter(RendezVousServiceImpl.DERNIER_CRENEAU);
             h = h.plusMinutes(RendezVousServiceImpl.DUREE_MINUTES)) {
            heure.addItem(h);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        if (champPatient != null) {
            panel.add(Charte.libelle("Patient"));
            panel.add(champPatient);
        }
        panel.add(Charte.libelle("Date (jj/mm/aaaa)"));
        panel.add(date);
        panel.add(Charte.libelle("Heure de début"));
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
