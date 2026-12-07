package ma.dental_ops.ui.view;

import ma.dental_ops.ui.view.charte.Badge;
import ma.dental_ops.ui.view.charte.CartePanel;
import ma.dental_ops.ui.view.charte.Charte;
import ma.dental_ops.ui.view.charte.IconeCharte;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.function.BooleanSupplier;

/**
 * Assemblages communs aux écrans Caisse, Situation financière, Rendez-vous, Patients et menu principal.
 * Les couleurs, polices et composants viennent tous du kit {@link Charte}.
 */
final class ElementsVue {

    private ElementsVue() {
    }

    /** Fond et marges d'un écran, avec l'en-tête du kit déjà placé en haut. */
    static JPanel zoneTravail(JPanel enTete) {
        JPanel zone = new JPanel(new BorderLayout(0, 14));
        zone.setBackground(Charte.FOND);
        zone.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        enTete.setBorder(null); // les marges sont celles de la zone
        zone.add(enTete, BorderLayout.NORTH);
        return zone;
    }

    /** Boutons d'une fenêtre, alignés à droite. */
    static JPanel barreBoutons(JButton... boutons) {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        barre.setOpaque(false);
        for (JButton b : boutons) {
            barre.add(b);
        }
        return barre;
    }

    /**
     * Petite fenêtre de saisie modale. La fenêtre reste ouverte tant que {@code controle} renvoie false.
     *
     * @return true si la saisie est validée, false si elle est annulée
     */
    static boolean saisir(Window parent, IconeCharte.Type icone, String titre, String sousTitre,
                          JComponent contenu, String action, BooleanSupplier controle) {
        JDialog fenetre = new JDialog(parent, titre, Dialog.ModalityType.APPLICATION_MODAL);
        boolean[] valide = {false};
        JPanel zone = zoneTravail(Charte.enTete(icone, titre, sousTitre));
        CartePanel carte = Charte.carte(18);
        carte.setLayout(new BorderLayout());
        carte.add(contenu, BorderLayout.CENTER);
        zone.add(carte, BorderLayout.CENTER);

        JButton valider = Charte.boutonPrincipal(action, null);
        JButton annuler = Charte.boutonSecondaire("Annuler", null);
        valider.addActionListener(e -> {
            if (controle.getAsBoolean()) {
                valide[0] = true;
                fenetre.dispose();
            } else {
                fenetre.pack(); // place pour le message d'erreur
            }
        });
        annuler.addActionListener(e -> fenetre.dispose());
        zone.add(barreBoutons(annuler, valider), BorderLayout.SOUTH);

        fenetre.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        fenetre.setContentPane(zone);
        fenetre.getRootPane().setDefaultButton(valider);
        fenetre.pack();
        fenetre.setLocationRelativeTo(parent);
        fenetre.setVisible(true);
        return valide[0];
    }

    /** Onglets aux couleurs du kit : onglet actif turquoise clair, souligné en turquoise. */
    static JTabbedPane onglets() {
        JTabbedPane onglets = new JTabbedPane();
        onglets.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(8, 18, 8, 18);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(1, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(Graphics g, int placement, int i, int x, int y, int w, int h,
                                              boolean actif) {
                g.setColor(actif ? Charte.TURQUOISE_CLAIR : Charte.FOND);
                g.fillRect(x, y, w, h);
                if (actif) {
                    g.setColor(Charte.TURQUOISE);
                    g.fillRect(x, y + h - 3, w, 3);
                }
            }

            @Override
            protected void paintTabBorder(Graphics g, int placement, int i, int x, int y, int w, int h,
                                          boolean actif) {
            }

            @Override
            protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects, int i,
                                               Rectangle icone, Rectangle texte, boolean actif) {
            }

            @Override
            protected void paintContentBorder(Graphics g, int placement, int actif) {
                int y = calculateTabAreaHeight(placement, runCount, maxTabHeight);
                g.setColor(Charte.BORDURE);
                g.drawLine(0, y, tabPane.getWidth(), y);
            }
        });
        onglets.setFont(Charte.TEXTE_GRAS);
        onglets.setForeground(Charte.PETROLE);
        onglets.setBackground(Charte.FOND);
        return onglets;
    }

    /** Carte d'indicateur : libellé gris et valeur en gras colorée. */
    static JPanel indicateur(String libelle, JLabel valeur, Color couleur) {
        CartePanel carte = new CartePanel(16, Charte.TURQUOISE_CLAIR, Charte.BORDURE);
        carte.setLayout(new GridLayout(2, 1, 0, 4));
        carte.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JLabel l = new JLabel(libelle);
        l.setFont(Charte.PETIT);
        l.setForeground(Charte.TEXTE_SECONDAIRE);
        valeur.setFont(Charte.police(Font.BOLD, 18));
        valeur.setForeground(couleur);
        carte.add(l);
        carte.add(valeur);
        return carte;
    }

    /** Tableau du kit, dans une carte blanche. */
    static JComponent tableau(JTable table) {
        Charte.styliserTable(table, 36);
        CartePanel carte = Charte.carte(8);
        carte.setLayout(new BorderLayout());
        carte.add(Charte.defilement(table), BorderLayout.CENTER);
        return carte;
    }

    /** Largeurs préférées des colonnes affichées. */
    static void largeurs(JTable table, int... largeurs) {
        for (int i = 0; i < largeurs.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
    }

    /** Aligne à droite des colonnes de montants. */
    static void alignerADroite(JTable table, int... colonnes) {
        DefaultTableCellRenderer droite = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, false, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 14));
                return this;
            }
        };
        droite.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : colonnes) {
            table.getColumnModel().getColumn(c).setCellRenderer(droite);
        }
    }

    /** Affiche la colonne Statut (facture, rendez-vous ou patient) avec le badge du kit. */
    static void badgeStatut(JTable table, int colonne) {
        Badge badge = new Badge();
        table.getColumnModel().getColumn(colonne).setCellRenderer((t, valeur, selection, focus, ligne, col) ->
                configurer(badge, valeur == null ? "" : valeur.toString()).ligne(selection, Charte.BLANC));
    }

    /** Pour les rendez-vous, mêmes couleurs que l'agenda (StylesAgenda). */
    private static Badge configurer(Badge badge, String statut) {
        return switch (statut) {
            // Factures
            case "EN_ATTENTE" -> badge.configurer("En attente", Charte.ORANGE_CLAIR, Charte.ORANGE);
            case "VALIDEE" -> badge.configurer("Validée", Charte.TURQUOISE_CLAIR, Charte.TURQUOISE);
            case "PAYEE" -> badge.configurer("Payée", Charte.VERT_CLAIR, Charte.VERT);
            case "ANNULEE" -> badge.configurer("Annulée", Charte.ROUGE_CLAIR, Charte.ROUGE);
            // Patients
            case "Actif" -> badge.configurer(statut, Charte.VERT_CLAIR, Charte.VERT);
            // Rendez-vous
            case "PLANIFIE" -> badge.configurer("Planifié", Charte.BLEU_CLAIR, Charte.BLEU);
            case "CONFIRME" -> badge.configurer("Confirmé", Charte.VERT_CLAIR, Charte.VERT);
            case "ARRIVE" -> badge.configurer("Arrivé", Charte.ORANGE_CLAIR, Charte.ORANGE);
            case "EN_COURS" -> badge.configurer("En cours", Charte.ORANGE_CLAIR, Charte.ORANGE);
            case "TERMINE" -> badge.configurer("Terminé", Charte.GRIS_CLAIR, Charte.TEXTE_SECONDAIRE);
            case "ANNULE" -> badge.configurer("Annulé", Charte.ROUGE_CLAIR, Charte.ROUGE);
            case "ABSENT" -> badge.configurer("Absent", Charte.ROUGE_CLAIR, Charte.ROUGE);
            default -> badge.configurer(statut, Charte.GRIS_CLAIR, Charte.TEXTE_SECONDAIRE);
        };
    }
}
