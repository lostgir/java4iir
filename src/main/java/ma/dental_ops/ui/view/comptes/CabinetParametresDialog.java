package ma.dental_ops.ui.view.comptes;

import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.service.implementation.CabinetServiceImpl;
import ma.dental_ops.ui.controller.GestionComptesController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;

/** Paramètres du cabinet (CA-07 : ils persistent après redémarrage). */
public class CabinetParametresDialog extends JDialog {

    private final ChampsFormulaire formulaire = new ChampsFormulaire();
    private final JTextField nom = new JTextField(26);
    private final JTextField adresse = new JTextField(26);
    private final JTextField telephone = new JTextField(26);
    private final JTextField email = new JTextField(26);
    private final JTextField logo = new JTextField(20);

    public CabinetParametresDialog(Window parent, GestionComptesController controller) {
        super(parent, "Paramètres du cabinet", ModalityType.APPLICATION_MODAL);

        JButton parcourir = new JButton("Parcourir…");
        parcourir.addActionListener(e -> choisirLogo());
        JPanel ligneLogo = new JPanel(new BorderLayout(6, 0));
        ligneLogo.add(logo, BorderLayout.CENTER);
        ligneLogo.add(parcourir, BorderLayout.EAST);

        formulaire.ajouter(CabinetServiceImpl.CHAMP_NOM, "Nom du cabinet *", nom);
        formulaire.ajouter(CabinetServiceImpl.CHAMP_ADRESSE, "Adresse", adresse);
        formulaire.ajouter(CabinetServiceImpl.CHAMP_TELEPHONE, "Téléphone", telephone);
        formulaire.ajouter(CabinetServiceImpl.CHAMP_EMAIL, "E-mail", email);
        formulaire.ajouter(CabinetServiceImpl.CHAMP_LOGO, "Logo", ligneLogo);

        try {
            CabinetDto actuel = controller.getParametresCabinet();
            nom.setText(actuel.nom());
            adresse.setText(actuel.adresse());
            telephone.setText(actuel.telephone());
            email.setText(actuel.email());
            logo.setText(actuel.logoChemin());
        } catch (RuntimeException erreur) {
            formulaire.afficher(erreur);
        }

        JButton enregistrer = new JButton("Enregistrer");
        JButton fermer = new JButton("Fermer");
        enregistrer.addActionListener(e -> {
            try {
                controller.enregistrerParametresCabinet(new CabinetDto(nom.getText(), adresse.getText(),
                        telephone.getText(), email.getText(), logo.getText()));
                dispose();
            } catch (RuntimeException erreur) {
                formulaire.afficher(erreur);
                pack();
            }
        });
        fermer.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(enregistrer);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        actions.add(fermer);
        actions.add(enregistrer);

        setLayout(new BorderLayout());
        add(formulaire, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }

    private void choisirLogo() {
        JFileChooser choix = new JFileChooser();
        choix.setFileFilter(new FileNameExtensionFilter("Images (png, jpg)", "png", "jpg", "jpeg"));
        if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            logo.setText(choix.getSelectedFile().getAbsolutePath());
        }
    }
}
