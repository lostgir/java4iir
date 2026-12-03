package ma.dental_ops.ui.view.comptes;

import ma.dental_ops.dto.utilisateur.UtilisateurDto;
import ma.dental_ops.service.api.UtilisateurFormValidator;
import ma.dental_ops.ui.controller.GestionComptesController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;

/** Réinitialisation du mot de passe d'un compte par le médecin. */
public class MotDePasseDialog extends JDialog {

    private final ChampsFormulaire formulaire = new ChampsFormulaire();
    private final JPasswordField motDePasse = new JPasswordField(22);
    private final JPasswordField confirmation = new JPasswordField(22);
    private boolean enregistre;

    public MotDePasseDialog(Window parent, GestionComptesController controller, UtilisateurDto compte) {
        super(parent, "Nouveau mot de passe — " + compte.login(), ModalityType.APPLICATION_MODAL);

        formulaire.ajouter(UtilisateurFormValidator.CHAMP_MOT_DE_PASSE, "Nouveau mot de passe *", motDePasse);
        formulaire.ajouter(UtilisateurFormValidator.CHAMP_CONFIRMATION, "Confirmation *", confirmation);

        JButton enregistrer = new JButton("Enregistrer");
        JButton annuler = new JButton("Annuler");
        enregistrer.addActionListener(e -> {
            try {
                controller.reinitialiserMotDePasse(compte.id(),
                        new String(motDePasse.getPassword()), new String(confirmation.getPassword()));
                enregistre = true;
                dispose();
            } catch (RuntimeException erreur) {
                formulaire.afficher(erreur);
                pack();
            }
        });
        annuler.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(enregistrer);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        actions.add(annuler);
        actions.add(enregistrer);

        setLayout(new BorderLayout());
        add(formulaire, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean afficher() {
        setVisible(true);
        return enregistre;
    }
}
