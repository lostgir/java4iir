package ma.dental_ops.ui.view;

import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.dto.PatientRequestDTO;
import ma.dental_ops.dto.PatientSecretariatDTO;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Formulaire patient, utilisé pour la création (avec choix du médecin référent
 * du dossier médical) et pour la modification.
 */
public class PatientFormDialog extends JDialog {

    private final JTextField nom = new JTextField(22);
    private final JTextField prenom = new JTextField(22);
    private final JTextField telephone = new JTextField(22);
    private final JTextField email = new JTextField(22);
    private final JComboBox<MedecinItem> medecin = new JComboBox<>();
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
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        int ligne = 0;
        ligne = ajouter(form, c, ligne, "Nom * :", nom);
        ligne = ajouter(form, c, ligne, "Prénom * :", prenom);
        ligne = ajouter(form, c, ligne, "Téléphone :", telephone);
        ligne = ajouter(form, c, ligne, "Email :", email);
        if (creation) {
            ajouter(form, c, ligne, "Médecin référent * :", medecin);
        }

        JButton enregistrer = new JButton(creation ? "Créer le patient et son dossier" : "Enregistrer");
        JButton annuler = new JButton("Annuler");
        enregistrer.addActionListener(e -> {
            if (nom.getText().isBlank() || prenom.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Le nom et le prénom sont obligatoires.");
                return;
            }
            if (creation && medecin.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Aucun médecin actif : impossible de créer le dossier médical.");
                return;
            }
            valide = true;
            dispose();
        });
        annuler.addActionListener(e -> dispose());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(annuler);
        boutons.add(enregistrer);
        getRootPane().setDefaultButton(enregistrer);

        add(form, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private static int ajouter(JPanel form, GridBagConstraints c, int ligne, String libelle, JComponent champ) {
        c.gridx = 0;
        c.gridy = ligne;
        form.add(new JLabel(libelle), c);
        c.gridx = 1;
        form.add(champ, c);
        return ligne + 1;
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
