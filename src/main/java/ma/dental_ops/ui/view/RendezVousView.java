package ma.dental_ops.ui.view;

import ma.dental_ops.common.security.Session;
import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.dto.RendezVousDTO;
import ma.dental_ops.dto.RendezVousDuJour;
import ma.dental_ops.dto.ResponseDTO;
import ma.dental_ops.service.implementation.RendezVousServiceImpl;
import ma.dental_ops.ui.controller.RendezVousController;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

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
        setSize(1140, 660);
        setMinimumSize(new Dimension(1100, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construire();
        charger();
    }

    private void construire() {
        // --- En-tête : titre + bouton principal (maquette E-08) ---
        JButton nouveau = Charte.boutonPrincipal("Nouveau rendez-vous", IconeCharte.Type.PLUS);
        nouveau.addActionListener(e -> planifier());
        JPanel zone = ElementsVue.zoneTravail(Charte.enTete(IconeCharte.Type.CALENDRIER, "Rendez-vous",
                "Agenda du jour · créneaux de " + RendezVousServiceImpl.DUREE_MINUTES
                        + " min, sans chevauchement", nouveau));

        // --- Navigation par jour ---
        JButton veille = Charte.boutonSecondaire("", IconeCharte.Type.CHEVRON_GAUCHE);
        JButton lendemain = Charte.boutonSecondaire("", IconeCharte.Type.CHEVRON_DROITE);
        JButton aujourdhui = Charte.boutonSecondaire("Aujourd'hui", null);
        JButton afficher = Charte.boutonSecondaire("Afficher", null);
        veille.setToolTipText("Jour précédent");
        lendemain.setToolTipText("Jour suivant");
        veille.addActionListener(e -> { jour = jour.minusDays(1); charger(); });
        lendemain.addActionListener(e -> { jour = jour.plusDays(1); charger(); });
        aujourdhui.addActionListener(e -> { jour = LocalDate.now(); charger(); });
        afficher.addActionListener(e -> lireDateEtCharger());
        champDate.addActionListener(e -> lireDateEtCharger());
        champDate.setToolTipText("jj/mm/aaaa");
        libelleJour.setFont(Charte.TITRE_CARTE);
        libelleJour.setForeground(Charte.PETROLE);
        compteur.setFont(Charte.TEXTE_NORMAL);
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

        // --- Agenda du jour ---
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JComponent agenda = ElementsVue.tableau(table);
        ElementsVue.badgeStatut(table, 4);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setMaxWidth(90);
        table.getColumnModel().getColumn(2).setMaxWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setMaxWidth(170);
        JPanel centre = new JPanel(new BorderLayout(0, 12));
        centre.setOpaque(false);
        centre.add(navigation, BorderLayout.NORTH);
        centre.add(agenda, BorderLayout.CENTER);
        zone.add(centre, BorderLayout.CENTER);

        // --- Actions sur le RDV sélectionné + légende ---
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        JButton deplacer = Charte.boutonSecondaire("Déplacer", null);
        JButton confirmer = Charte.boutonSecondaire("Confirmer", null);
        JButton annuler = Charte.boutonDanger("Annuler le RDV", null);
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
        legende.add(pastille("Planifié", Charte.BLEU));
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
        l.setFont(Charte.TEXTE_NORMAL);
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

    // --- Nouveau RDV : choix du patient dans la liste (ou création), puis du créneau ---
    private void planifier() {
        try {
            PatientSecretariatDTO patient = choisirPatient();
            if (patient == null) return;

            JComboBox<PatientItem> choixPatient = new JComboBox<>();
            choixPatient.addItem(new PatientItem(patient));

            Creneau creneau = demanderCreneau("Nouveau rendez-vous", choixPatient);
            if (creneau == null) return;

            if (afficher(controller.planifier(patient.getId(), creneau.date(), creneau.heure()))) {
                jour = creneau.date();
                charger();
            }
        } catch (RuntimeException ex) {
            erreur(ex);
        }
    }

    /** Liste de tous les patients actifs, filtrée pendant la saisie ; renvoie null si annulé. */
    private PatientSecretariatDTO choisirPatient() {
        java.util.List<PatientSecretariatDTO> tous = new java.util.ArrayList<>(controller.listerPatientsActifs());
        DefaultListModel<PatientItem> modele = new DefaultListModel<>();
        JList<PatientItem> liste = new JList<>(modele);
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.setVisibleRowCount(10);
        liste.setFont(Charte.TEXTE_NORMAL);
        liste.setForeground(Charte.TEXTE);

        JTextField champRecherche = Charte.champ(new JTextField(24));
        JLabel erreurChoix = Charte.erreur();
        Runnable filtrer = () -> {
            String terme = champRecherche.getText().trim().toLowerCase();
            modele.clear();
            for (PatientSecretariatDTO p : tous) {
                PatientItem item = new PatientItem(p);
                if (terme.isEmpty() || item.toString().toLowerCase().contains(terme)) {
                    modele.addElement(item);
                }
            }
            if (modele.size() == 1) liste.setSelectedIndex(0);
        };
        champRecherche.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrer.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrer.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrer.run(); }
        });
        filtrer.run();

        JButton nouveau = Charte.boutonSecondaire("Nouveau patient", IconeCharte.Type.PLUS);
        nouveau.addActionListener(e -> {
            PatientSecretariatDTO cree = creerPatient(SwingUtilities.getWindowAncestor(nouveau));
            if (cree == null) return;
            tous.add(cree);
            champRecherche.setText("");
            for (int i = 0; i < modele.size(); i++) {
                if (modele.get(i).patient().getId().equals(cree.getId())) {
                    liste.setSelectedIndex(i);
                    liste.ensureIndexIsVisible(i);
                }
            }
            erreurChoix.setText(" ");
        });

        JPanel haut = new JPanel(new BorderLayout(0, 6));
        haut.setOpaque(false);
        haut.add(Charte.libelle("Nom ou téléphone"), BorderLayout.NORTH);
        haut.add(champRecherche, BorderLayout.CENTER);

        JPanel bas = new JPanel(new BorderLayout(10, 0));
        bas.setOpaque(false);
        bas.add(erreurChoix, BorderLayout.CENTER);
        bas.add(nouveau, BorderLayout.EAST);

        JScrollPane defilement = new JScrollPane(liste);
        defilement.setPreferredSize(new Dimension(420, 240));

        JPanel saisie = new JPanel(new BorderLayout(0, 10));
        saisie.setOpaque(false);
        saisie.add(haut, BorderLayout.NORTH);
        saisie.add(defilement, BorderLayout.CENTER);
        saisie.add(bas, BorderLayout.SOUTH);

        boolean valide = ElementsVue.saisir(this, IconeCharte.Type.RECHERCHE, "Rechercher le patient",
                "Choisissez le patient qui prend le rendez-vous, ou ajoutez-le", saisie, "Choisir", () -> {
            if (liste.getSelectedValue() == null) {
                erreurChoix.setText("Veuillez choisir un patient");
                return false;
            }
            return true;
        });
        return valide ? liste.getSelectedValue().patient() : null;
    }

    /** Formulaire patient existant ; renvoie le patient créé, ou null. */
    private PatientSecretariatDTO creerPatient(Window parent) {
        try {
            java.util.List<Utilisateur> medecins = controller.listerMedecins();
            Utilisateur connecte = Session.getInstance().getUtilisateurConnecte();
            Long parDefaut = connecte == null ? null : connecte.getIdUtilisateur();
            PatientFormDialog dialog = new PatientFormDialog(parent, medecins, parDefaut);
            dialog.setVisible(true);
            if (!dialog.estValide()) return null;
            ResponseDTO<PatientSecretariatDTO> reponse = controller.creerPatient(dialog.getDemande());
            JOptionPane.showMessageDialog(parent, reponse.message(),
                    reponse.succes() ? "Succès" : "Échec",
                    reponse.succes() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
            return reponse.succes() ? reponse.data() : null;
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return null;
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
    private Creneau demanderCreneau(String titre, JComboBox<?> champPatient) {
        JTextField date = Charte.champ(new JTextField(jour.format(FORMAT_DATE), 10));
        JComboBox<LocalTime> heure = new JComboBox<>();
        if (champPatient != null) Charte.liste(champPatient);
        for (LocalTime h = RendezVousServiceImpl.OUVERTURE; !h.isAfter(RendezVousServiceImpl.DERNIER_CRENEAU);
             h = h.plusMinutes(RendezVousServiceImpl.DUREE_MINUTES)) {
            heure.addItem(h);
        }
        Charte.liste(heure);

        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
        panel.setOpaque(false);
        if (champPatient != null) {
            panel.add(Charte.libelle("Patient"));
            panel.add(champPatient);
        }
        panel.add(Charte.libelle("Date (jj/mm/aaaa)"));
        panel.add(date);
        panel.add(Charte.libelle("Heure de début"));
        panel.add(heure);

        JLabel erreurDate = Charte.erreur();
        JPanel contenu = new JPanel(new BorderLayout(0, 6));
        contenu.setOpaque(false);
        contenu.add(panel, BorderLayout.CENTER);
        contenu.add(erreurDate, BorderLayout.SOUTH);

        LocalDate[] choisie = new LocalDate[1];
        boolean valide = ElementsVue.saisir(this, IconeCharte.Type.CALENDRIER, titre,
                "Créneaux de " + RendezVousServiceImpl.DUREE_MINUTES + " min", contenu, "Enregistrer", () -> {
            try {
                choisie[0] = LocalDate.parse(date.getText().trim(), FORMAT_DATE);
                return true;
            } catch (DateTimeParseException ex) {
                erreurDate.setText("Date invalide. Format attendu : jj/mm/aaaa");
                return false;
            }
        });
        return valide ? new Creneau(choisie[0], (LocalTime) heure.getSelectedItem()) : null;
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
