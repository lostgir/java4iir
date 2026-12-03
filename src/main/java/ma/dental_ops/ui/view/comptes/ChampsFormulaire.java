package ma.dental_ops.ui.view.comptes;

import ma.dental_ops.common.security.AccesRefuseException;
import ma.dental_ops.service.shared.exception.ValidationException;
import ma.dental_ops.ui.view.charte.Charte;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Formulaire de la charte : libellé au-dessus du champ et message d'erreur
 * sous chaque champ (use case « Afficher les erreurs par champ »).
 */
class ChampsFormulaire extends JPanel {

    private final Map<String, JLabel> erreurs = new LinkedHashMap<>();
    private final Map<String, JComponent> champs = new LinkedHashMap<>();
    private final JLabel erreurGenerale = Charte.erreur();
    private int ligne;
    private int colonne;

    ChampsFormulaire() {
        super(new GridBagLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 28, 4, 28));
        GridBagConstraints c = contraintes(0, 2);
        add(erreurGenerale, c);
        ligne++;
    }

    /** Champ sur toute la largeur. */
    void ajouter(String cle, String libelle, JComponent champ) {
        if (colonne == 1) {
            ligne += 3;
            colonne = 0;
        }
        placer(cle, libelle, champ, 0, 2);
        ligne += 3;
    }

    /** Deux champs côte à côte : appeler deux fois de suite. */
    void ajouterDemi(String cle, String libelle, JComponent champ) {
        placer(cle, libelle, champ, colonne, 1);
        if (colonne == 0) {
            colonne = 1;
        } else {
            colonne = 0;
            ligne += 3;
        }
    }

    private void placer(String cle, String libelle, JComponent champ, int x, int largeur) {
        GridBagConstraints c = contraintes(x, largeur);
        add(Charte.libelle(libelle), c);
        c = contraintes(x, largeur);
        c.gridy = ligne + 1;
        c.insets = new Insets(6, 0, 0, x == 0 && largeur == 1 ? 16 : 0);
        add(champ, c);
        JLabel erreur = Charte.erreur();
        c = contraintes(x, largeur);
        c.gridy = ligne + 2;
        c.insets = new Insets(3, 0, 8, 0);
        add(erreur, c);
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

    /** Traduit une exception du service en messages pour l'utilisateur. */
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

    private GridBagConstraints contraintes(int x, int largeur) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = ligne;
        c.gridwidth = largeur;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 0, x == 0 && largeur == 1 ? 16 : 0);
        return c;
    }

    /**
     * Met en page une fenêtre de saisie de la charte : en-tête (titre et
     * sous-titre), formulaire, puis boutons alignés à droite.
     */
    static void habiller(JDialog dialogue, String titre, String sousTitre, ChampsFormulaire formulaire,
                         JButton secondaire, JButton principal) {
        JPanel fond = new JPanel(new BorderLayout());
        fond.setBackground(Charte.BLANC);

        JLabel t = new JLabel(titre);
        t.setFont(Charte.police(Font.BOLD, 20));
        t.setForeground(Charte.PETROLE);
        JLabel st = new JLabel(sousTitre);
        st.setFont(Charte.SOUS_TITRE);
        st.setForeground(Charte.TEXTE_SECONDAIRE);
        JPanel entete = new JPanel(new GridLayout(2, 1, 0, 4));
        entete.setOpaque(false);
        entete.setBorder(BorderFactory.createEmptyBorder(24, 28, 12, 28));
        entete.add(t);
        entete.add(st);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Charte.GRIS_CLAIR),
                BorderFactory.createEmptyBorder(16, 28, 20, 18)));
        actions.add(secondaire);
        actions.add(principal);

        fond.add(entete, BorderLayout.NORTH);
        fond.add(formulaire, BorderLayout.CENTER);
        fond.add(actions, BorderLayout.SOUTH);
        dialogue.setContentPane(fond);
        dialogue.getRootPane().setDefaultButton(principal);
        dialogue.setMinimumSize(new Dimension(520, 0));
        dialogue.pack();
        dialogue.setLocationRelativeTo(dialogue.getOwner());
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
