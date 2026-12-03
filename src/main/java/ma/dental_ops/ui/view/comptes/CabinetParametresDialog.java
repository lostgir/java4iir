package ma.dental_ops.ui.view.comptes;

import ma.dental_ops.ui.view.charte.BoutonCharte;
import ma.dental_ops.ui.view.charte.Charte;

import ma.dental_ops.dto.cabinet.CabinetDto;
import ma.dental_ops.service.api.UtilisateurFormValidator;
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
    private final JTextField nom = Charte.champ(new JTextField(26));
    private final JTextField adresse = Charte.champ(new JTextField(26));
    private final JTextField telephone = Charte.champ(new JTextField(26));
    private final JTextField email = Charte.champ(new JTextField(26));
    private final JTextField logo = Charte.champ(new JTextField(20));

    public CabinetParametresDialog(Window parent, GestionComptesController controller) {
        super(parent, "Paramètres du cabinet", ModalityType.APPLICATION_MODAL);

        BoutonCharte parcourir = Charte.boutonSecondaire("Parcourir…", null);
        parcourir.addActionListener(e -> choisirLogo());
        JPanel ligneLogo = new JPanel(new BorderLayout(8, 0));
        ligneLogo.setOpaque(false);
        ligneLogo.add(logo, BorderLayout.CENTER);
        ligneLogo.add(parcourir, BorderLayout.EAST);

        formulaire.ajouter(UtilisateurFormValidator.CHAMP_NOM, "Nom du cabinet *", nom);
        formulaire.ajouter(UtilisateurFormValidator.CHAMP_ADRESSE, "Adresse", adresse);
        formulaire.ajouterDemi(UtilisateurFormValidator.CHAMP_TELEPHONE, "Téléphone", telephone);
        formulaire.ajouterDemi(UtilisateurFormValidator.CHAMP_EMAIL, "E-mail", email);
        formulaire.ajouter(UtilisateurFormValidator.CHAMP_LOGO, "Logo", ligneLogo);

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

        BoutonCharte enregistrer = Charte.boutonPrincipal("Enregistrer", null);
        BoutonCharte fermer = Charte.boutonSecondaire("Fermer", null);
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
        ChampsFormulaire.habiller(this, "Paramètres du cabinet",
                "Ces informations apparaissent sur les documents imprimés.", formulaire, fermer, enregistrer);
    }

    private void choisirLogo() {
        JFileChooser choix = new JFileChooser();
        choix.setFileFilter(new FileNameExtensionFilter("Images (png, jpg)", "png", "jpg", "jpeg"));
        if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            logo.setText(choix.getSelectedFile().getAbsolutePath());
        }
    }
}
