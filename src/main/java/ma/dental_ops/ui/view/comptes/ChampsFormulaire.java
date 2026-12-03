package ma.dental_ops.ui.view.comptes;

import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.service.shared.exception.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formulaire avec un message d'erreur sous chaque champ
 * (use case « Afficher les erreurs par champ »).
 */
class ChampsFormulaire extends JPanel {

    static final Color ROUGE = new Color(185, 28, 28);

    private final Map<String, JLabel> erreurs = new LinkedHashMap<>();
    private final Map<String, JComponent> champs = new LinkedHashMap<>();
    private final JLabel erreurGenerale = etiquetteErreur();
    private int ligne;

    ChampsFormulaire() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        GridBagConstraints c = contraintes(0, 2);
        add(erreurGenerale, c);
        ligne++;
    }

    void ajouter(String cle, String libelle, JComponent champ) {
        GridBagConstraints c = contraintes(0, 1);
        c.weightx = 0;
        add(new JLabel(libelle), c);

        c = contraintes(1, 1);
        add(champ, c);
        ligne++;

        JLabel erreur = etiquetteErreur();
        c = contraintes(1, 1);
        c.insets = new Insets(0, 4, 6, 4);
        add(erreur, c);
        ligne++;

        erreurs.put(cle, erreur);
        champs.put(cle, champ);
    }

    void effacerErreurs() {
        erreurs.values().forEach(e -> e.setText(" "));
        erreurGenerale.setText(" ");
    }

    /** Affiche chaque message sous son champ ; un message sans champ va en haut du formulaire. */
    void afficherErreurs(Map<String, String> messages) {
        effacerErreurs();
        StringBuilder sansChamp = new StringBuilder();
        JComponent premier = null;
        for (Map.Entry<String, String> e : messages.entrySet()) {
            JLabel label = erreurs.get(e.getKey());
            if (label != null) {
                label.setText(e.getValue());
                if (premier == null) {
                    premier = champs.get(e.getKey());
                }
            } else {
                sansChamp.append(e.getValue()).append(' ');
            }
        }
        erreurGenerale.setText(sansChamp.isEmpty() ? " " : sansChamp.toString().trim());
        if (premier != null) {
            premier.requestFocusInWindow();
        }
    }

    void afficherErreurGenerale(String message) {
        effacerErreurs();
        erreurGenerale.setText(message);
    }

    /**
     * Traduit une exception du service en messages pour l'utilisateur.
     * @return true si l'erreur a été affichée dans le formulaire
     */
    boolean afficher(RuntimeException erreur) {
        if (erreur instanceof ValidationException validation) {
            afficherErreurs(validation.getErreurs());
        } else if (erreur instanceof AccesRefuseException || erreur instanceof IllegalArgumentException) {
            afficherErreurGenerale(erreur.getMessage());
        } else {
            afficherErreurGenerale("Opération impossible pour le moment. Vérifiez que la base de données est démarrée.");
        }
        return true;
    }

    private GridBagConstraints contraintes(int colonne, int largeur) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = colonne;
        c.gridy = ligne;
        c.gridwidth = largeur;
        c.weightx = colonne == 0 ? 0 : 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 4, 0, 4);
        return c;
    }

    private static JLabel etiquetteErreur() {
        JLabel label = new JLabel(" ");
        label.setForeground(ROUGE);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 12f));
        return label;
    }

    /** Message d'erreur hors formulaire (ex. action sur la liste). */
    static void message(Component parent, RuntimeException erreur) {
        String texte;
        if (erreur instanceof ValidationException validation) {
            texte = String.join("\n", validation.getErreurs().values());
        } else if (erreur instanceof AccesRefuseException || erreur instanceof IllegalArgumentException) {
            texte = erreur.getMessage();
        } else {
            texte = "Opération impossible pour le moment. Vérifiez que la base de données est démarrée.";
        }
        JOptionPane.showMessageDialog(parent, texte, "Action refusée", JOptionPane.WARNING_MESSAGE);
    }
}
