package ma.dental_ops.ui.view;

import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Formulaire patient, utilisé pour la création (avec choix du médecin référent
 * du dossier médical) et pour la modification. Aux couleurs de la charte (chap. 3.2).
 */
public class PatientFormDialog extends JDialog {
    private static final int LARGEUR_LIBELLE = 140;

    private final JTextField nom = Charte.champ(new JTextField(24));
    private final JTextField prenom = Charte.champ(new JTextField(24));
    private final JTextField telephone = Charte.champ(new JTextField(24));
    private final JTextField email = Charte.champ(new JTextField(24));
    private final JComboBox<MedecinItem> medecin = new JComboBox<>();
    private final JLabel erreurNom = Charte.erreur();
    private final JLabel erreurPrenom = Charte.erreur();
    private final JLabel erreurMedecin = Charte.erreur();
    private final Long patientId;
    private boolean valide;

    /** Création : la liste des médecins sert à choisir le référent du dossier. */
    public PatientFormDialog(Window parent, List<Utilisateur> medecins, Long medecinParDefaut) {
        super(parent, "Nouveau patient", ModalityType.APPLICATION_MODAL);
        this.patientId = null;
        for (Utilisateur m : medecins) {
            MedecinItem item = new MedecinItem(m);
            medecin.addItem(item);
            if (m.getIdUtilisateur().equals(medecinParDefaut)) {
                medecin.setSelectedItem(item);
            }
        }
        construire(true);
    }

    /** Modification d'un patient existant. */
    public PatientFormDialog(Window parent, PatientSecretariatDTO patient) {
        super(parent, "Modifier le patient n° " + patient.getId(), ModalityType.APPLICATION_MODAL);
        this.patientId = patient.getId();
        nom.setText(patient.getNom());
        prenom.setText(patient.getPrenom());
        telephone.setText(patient.getTelephone());
        email.setText(patient.getEmail());
        construire(false);
    }

    private void construire(boolean creation) {
        JPanel zone = ElementsVue.zoneTravail(Charte.enTete(IconeCharte.Type.UTILISATEURS,
                creation ? "Nouveau patient" : "Modifier le patient",
                creation ? "Le dossier médical est créé en même temps que le patient."
                         : "Patient n° " + patientId + " · les champs marqués * sont obligatoires."));

        JPanel form = Charte.carte(18);
        form.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        int ligne = 0;
        ligne = ajouter(form, c, ligne, "Nom *", nom, erreurNom);
        ligne = ajouter(form, c, ligne, "Prénom *", prenom, erreurPrenom);
        ligne = ajouter(form, c, ligne, "Téléphone", telephone, null);
        ligne = ajouter(form, c, ligne, "E-mail", email, null);
        if (creation) {
            Charte.liste(medecin);
            ajouter(form, c, ligne, "Médecin référent *", medecin, erreurMedecin);
        }
        zone.add(form, BorderLayout.CENTER);

        JButton enregistrer = Charte.boutonPrincipal(creation ? "Créer le patient et son dossier" : "Enregistrer", null);
        JButton annuler = Charte.boutonSecondaire("Annuler", null);
        enregistrer.addActionListener(e -> {
            if (verifier(creation)) {
                valide = true;
                dispose();
            }
        });
        annuler.addActionListener(e -> dispose());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(enregistrer);
        zone.add(boutons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(enregistrer);

        setContentPane(zone);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    /** Contrôles de saisie affichés près des champs (zone d'erreur de la charte). */
    private boolean verifier(boolean creation) {
        erreurNom.setText(nom.getText().isBlank() ? "Le nom est obligatoire." : " ");
        erreurPrenom.setText(prenom.getText().isBlank() ? "Le prénom est obligatoire." : " ");
        erreurMedecin.setText(creation && medecin.getSelectedItem() == null
                ? "Aucun médecin actif : impossible de créer le dossier médical." : " ");
        pack(); // la fenêtre s'agrandit si un message d'erreur est plus long que le champ
        if (!erreurNom.getText().isBlank()) { nom.requestFocusInWindow(); return false; }
        if (!erreurPrenom.getText().isBlank()) { prenom.requestFocusInWindow(); return false; }
        return erreurMedecin.getText().isBlank();
    }

    private static int ajouter(JPanel form, GridBagConstraints c, int ligne, String libelle,
                               JComponent champ, JLabel erreur) {
        c.gridx = 0;
        c.gridy = ligne;
        c.weightx = 0;
        c.insets = new Insets(4, 0, 0, 16);
        JLabel l = Charte.libelle(libelle);
        // Colonne des libellés à largeur fixe : jamais tronquée
        Dimension taille = new Dimension(Math.max(LARGEUR_LIBELLE, l.getPreferredSize().width),
                l.getPreferredSize().height);
        l.setPreferredSize(taille);
        l.setMinimumSize(taille);
        form.add(l, c);
        c.gridx = 1;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 0, 0);
        form.add(champ, c);
        // Même espacement pour toutes les lignes : une zone d'erreur (vide) sous chaque champ
        c.gridy = ligne + 1;
        c.insets = new Insets(2, 2, 2, 0);
        form.add(erreur != null ? erreur : Charte.erreur(), c);
        return ligne + 2;
    }

    /** Vrai si l'utilisateur a cliqué sur Enregistrer. */
    public boolean estValide() {
        return valide;
    }

    /** Données saisies, à envoyer au service. */
    public PatientRequestDTO getDemande() {
        MedecinItem item = (MedecinItem) medecin.getSelectedItem();
        return PatientRequestDTO.builder()
                .id(patientId)
                .nom(nom.getText())
                .prenom(prenom.getText())
                .telephone(telephone.getText())
                .email(email.getText())
                .medecinId(item == null ? null : item.medecin().getIdUtilisateur())
                .build();
    }

    private record MedecinItem(Utilisateur medecin) {
        @Override public String toString() {
            return "Dr " + medecin.getPrenomUtilisateur() + " " + medecin.getNomUtilisateur();
        }
    }
}
