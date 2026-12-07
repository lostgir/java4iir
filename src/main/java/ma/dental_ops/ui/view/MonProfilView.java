package ma.dental_ops.ui.view;

import ma.dental_ops.domain.Utilisateur;
import ma.dental_ops.ui.controller.UtilisateurController;
import ma.dental_ops.ui.view.charte.Badge;
import ma.dental_ops.ui.view.charte.CartePanel;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

import javax.swing.*;
import java.awt.*;

/**
 * E-02 : profil de l'utilisateur connecté, aux couleurs de la charte.
 * L'identifiant et le rôle restent en lecture seule (gérés par le médecin, US-18).
 */
public class MonProfilView extends JDialog {
    private final UtilisateurController controller;
    private final java.util.function.Consumer<Utilisateur> apresSauvegarde;
    private Utilisateur utilisateur;

    private final JTextField nom = Charte.champ(new JTextField(18));
    private final JTextField prenom = Charte.champ(new JTextField(18));
    private final JTextField telephone = Charte.champ(new JTextField(18));
    private final JTextField login = Charte.champ(new JTextField(18));
    private final JTextField role = Charte.champ(new JTextField(18));
    private final JButton modifier = Charte.boutonPrincipal("Modifier mon profil", IconeCharte.Type.CRAYON);
    private final JButton enregistrer = Charte.boutonPrincipal("Enregistrer", null);
    private final JButton annuler = Charte.boutonSecondaire("Annuler", null);
    private final JButton fermer = Charte.boutonSecondaire("Fermer", null);
    private final JLabel erreur = Charte.erreur();

    private final JLabel lblNomComplet = new JLabel();
    private final Initiales initiales = new Initiales();
    private final Badge badgeRole = new Badge();

    public MonProfilView(Window owner, Utilisateur utilisateur, UtilisateurController controller,
                         java.util.function.Consumer<Utilisateur> apresSauvegarde) {
        super(owner, "Mon profil", ModalityType.APPLICATION_MODAL);
        this.utilisateur = utilisateur;
        this.controller = controller;
        this.apresSauvegarde = apresSauvegarde;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construireFormulaire();
        afficher(utilisateur);
        modeEdition(false);
        setSize(560, 480);
        setMinimumSize(new Dimension(500, 460));
        setLocationRelativeTo(owner);
    }

    private void construireFormulaire() {
        JPanel racine = new JPanel(new BorderLayout(0, 16));
        racine.setBackground(Charte.FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        // En-tête : initiales, nom complet et rôle
        lblNomComplet.setFont(Charte.police(Font.BOLD, 20));
        lblNomComplet.setForeground(Charte.PETROLE);
        JLabel sousTitre = new JLabel("Vos informations personnelles");
        sousTitre.setFont(Charte.SOUS_TITRE);
        sousTitre.setForeground(Charte.TEXTE_SECONDAIRE);
        badgeRole.setPreferredSize(new Dimension(130, 28));
        JPanel textes = new JPanel(new GridLayout(3, 1, 0, 2));
        textes.setOpaque(false);
        textes.add(lblNomComplet);
        textes.add(sousTitre);
        JPanel ligneBadge = new JPanel(new BorderLayout());
        ligneBadge.setOpaque(false);
        ligneBadge.add(badgeRole, BorderLayout.WEST);
        textes.add(ligneBadge);
        JPanel entete = new JPanel(new BorderLayout(16, 0));
        entete.setOpaque(false);
        entete.add(initiales, BorderLayout.WEST);
        entete.add(textes, BorderLayout.CENTER);
        racine.add(entete, BorderLayout.NORTH);

        // Carte du formulaire : libellé au-dessus de chaque champ
        CartePanel carte = Charte.carte(20);
        carte.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0.5;
        c.anchor = GridBagConstraints.NORTHWEST;
        ajouterChamp(carte, c, 0, 0, "Nom *", nom);
        ajouterChamp(carte, c, 1, 0, "Prénom *", prenom);
        ajouterChamp(carte, c, 0, 2, "Téléphone", telephone);
        ajouterChamp(carte, c, 1, 2, "Identifiant", login);
        ajouterChamp(carte, c, 0, 4, "Rôle", role);
        c.gridx = 0;
        c.gridy = 6;
        c.gridwidth = 2;
        c.weighty = 1;
        c.insets = new Insets(4, 0, 0, 0);
        carte.add(erreur, c);

        JLabel note = new JLabel("L'identifiant et le rôle sont gérés par le médecin (Comptes et paramètres).");
        note.setFont(Charte.PETIT);
        note.setForeground(Charte.TEXTE_SECONDAIRE);
        JPanel centre = new JPanel(new BorderLayout(0, 8));
        centre.setOpaque(false);
        centre.add(carte, BorderLayout.CENTER);
        centre.add(note, BorderLayout.SOUTH);
        racine.add(centre, BorderLayout.CENTER);

        login.setEditable(false);
        role.setEditable(false);
        lectureSeule(login);
        lectureSeule(role);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(fermer);
        actions.add(annuler);
        actions.add(enregistrer);
        actions.add(modifier);
        racine.add(actions, BorderLayout.SOUTH);

        modifier.addActionListener(e -> {
            modeEdition(true);
            nom.requestFocusInWindow();
        });
        annuler.addActionListener(e -> {
            afficher(utilisateur);
            modeEdition(false);
        });
        enregistrer.addActionListener(e -> sauvegarder());
        fermer.addActionListener(e -> dispose());
        setContentPane(racine);
    }

    private static void ajouterChamp(JPanel carte, GridBagConstraints c, int x, int y, String libelle, JTextField champ) {
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = 1;
        c.weighty = 0;
        c.insets = new Insets(y == 0 ? 0 : 12, x == 0 ? 0 : 8, 6, x == 0 ? 8 : 0);
        carte.add(Charte.libelle(libelle), c);
        c.gridy = y + 1;
        c.insets = new Insets(0, x == 0 ? 0 : 8, 0, x == 0 ? 8 : 0);
        carte.add(champ, c);
    }

    /** Champ grisé : on voit tout de suite qu'il ne se modifie pas. */
    private static void lectureSeule(JTextField champ) {
        champ.setBackground(Charte.GRIS_CLAIR);
        champ.setForeground(Charte.TEXTE_SECONDAIRE);
        champ.setFocusable(false);
    }

    private void afficher(Utilisateur u) {
        nom.setText(u.getNomUtilisateur());
        prenom.setText(u.getPrenomUtilisateur());
        telephone.setText(u.getTelephone() == null ? "" : u.getTelephone());
        login.setText(u.getLogin());
        String libelleRole = u.getStatutUtilisateur() == null ? "" : switch (u.getStatutUtilisateur()) {
            case MEDECIN -> "Médecin";
            case SECRETAIRE -> "Secrétaire";
        };
        role.setText(libelleRole);
        String complet = ((u.getPrenomUtilisateur() == null ? "" : u.getPrenomUtilisateur()) + " "
                + (u.getNomUtilisateur() == null ? "" : u.getNomUtilisateur())).trim();
        lblNomComplet.setText(complet.isEmpty() ? u.getLogin() : complet);
        initiales.setTexte(initiales(u));
        badgeRole.configurer(libelleRole, Charte.TURQUOISE_CLAIR, Charte.PETROLE).ligne(false, Charte.FOND);
        erreur.setText(" ");
    }

    private static String initiales(Utilisateur u) {
        String p = u.getPrenomUtilisateur() == null ? "" : u.getPrenomUtilisateur().trim();
        String n = u.getNomUtilisateur() == null ? "" : u.getNomUtilisateur().trim();
        String i = (p.isEmpty() ? "" : p.substring(0, 1)) + (n.isEmpty() ? "" : n.substring(0, 1));
        return i.isEmpty() && u.getLogin() != null && !u.getLogin().isEmpty()
                ? u.getLogin().substring(0, 1).toUpperCase() : i.toUpperCase();
    }

    private void modeEdition(boolean edition) {
        for (JTextField champ : new JTextField[]{nom, prenom, telephone}) {
            champ.setEditable(edition);
            champ.setFocusable(edition);
            champ.setBackground(edition ? Charte.BLANC : Charte.FOND);
        }
        modifier.setVisible(!edition);
        fermer.setVisible(!edition);
        enregistrer.setVisible(edition);
        annuler.setVisible(edition);
        getRootPane().setDefaultButton(edition ? (JButton) enregistrer : null);
        erreur.setText(" ");
    }

    private void sauvegarder() {
        if (nom.getText().isBlank() || prenom.getText().isBlank()) {
            erreur.setText("Le nom et le prénom sont obligatoires.");
            return;
        }
        try {
            utilisateur = controller.enregistrerProfil(utilisateur.getIdUtilisateur(),
                    nom.getText(), prenom.getText(), telephone.getText());
            apresSauvegarde.accept(utilisateur);
            afficher(utilisateur);
            modeEdition(false);
            JOptionPane.showMessageDialog(this, "Profil enregistré.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException ex) {
            erreur.setText(ex.getMessage());
        }
    }

    /** Grand rond pétrole avec les initiales. */
    private static final class Initiales extends JComponent {
        private String texte = "";

        Initiales() {
            setPreferredSize(new Dimension(72, 72));
        }

        void setTexte(String texte) {
            this.texte = texte;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight()) - 1;
            g2.setColor(Charte.PETROLE);
            g2.fillOval(0, (getHeight() - d) / 2, d, d);
            g2.setColor(Charte.BLANC);
            g2.setFont(Charte.police(Font.BOLD, 24));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texte, (d - fm.stringWidth(texte)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
