package ma.dental_ops.ui.view;

import ma.dental_ops.ui.view.component.RoundedButton;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Charte graphique DentalSoft (compte rendu, chapitre 3.2) : couleurs, polices et
 * composants communs (boutons, en-tête d'écran, tableau, badge de statut, carte, zone d'erreur).
 * Les montants se formatent avec CaisseServiceImpl.formaterMAD (« 1 230,00 MAD »).
 */
public final class Charte {

    // --- 3.2 Couleurs ---
    /** Menu latéral, titres, en-têtes de tableaux. */
    public static final Color BLEU_PETROLE = new Color(0x0F5560);
    /** Boutons principaux, menu actif, liens. */
    public static final Color TURQUOISE = new Color(0x0E8C97);
    /** Survol, ligne sélectionnée, cartes. */
    public static final Color TURQUOISE_CLAIR = new Color(0xE0F4F5);
    /** Statuts positifs, montants réglés. */
    public static final Color VERT = new Color(0x2E9E6A);
    /** Statuts en attente. */
    public static final Color ORANGE = new Color(0xF59E0B);
    /** Erreurs, reste à payer. */
    public static final Color ROUGE = new Color(0xE53935);
    /** Zone de travail. */
    public static final Color FOND = new Color(0xF5FAFB);
    /** Texte courant. */
    public static final Color TEXTE = new Color(0x0B3C49);

    // Teintes dérivées (bordures, texte secondaire, survol du bouton principal)
    public static final Color BORDURE = new Color(0xCFE3E6);
    public static final Color TEXTE_SECONDAIRE = new Color(0x5B7A82);
    private static final Color TURQUOISE_SURVOL = new Color(0x0B7A84);

    // --- Polices : SansSerif 13–14 px, titres 22–24 px en gras ---
    public static final Font POLICE = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font POLICE_GRAS = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font POLICE_LIBELLE = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font POLICE_TITRE = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font POLICE_MONTANT = new Font(Font.SANS_SERIF, Font.BOLD, 20);

    private static final int ARRONDI = 10;

    private Charte() {
    }

    // =================================================================
    // Boutons
    // =================================================================

    /** Bouton principal : fond turquoise, texte blanc, angles arrondis. */
    public static JButton boutonPrincipal(String texte) {
        RoundedButton bouton = new RoundedButton(texte, ARRONDI);
        bouton.setBackground(TURQUOISE);
        bouton.setHoverBackground(TURQUOISE_SURVOL);
        bouton.setForeground(Color.WHITE);
        bouton.setFont(POLICE_GRAS);
        bouton.setHorizontalTextPosition(SwingConstants.RIGHT);
        bouton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return bouton;
    }

    /** Bouton secondaire : fond blanc, contour et texte turquoise, survol turquoise clair. */
    public static JButton boutonSecondaire(String texte) {
        RoundedButton bouton = new RoundedButton(texte, ARRONDI) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isEnabled() ? TURQUOISE : BORDURE);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, ARRONDI, ARRONDI));
                g2.dispose();
            }
        };
        bouton.setBackground(Color.WHITE);
        bouton.setHoverBackground(TURQUOISE_CLAIR);
        bouton.setForeground(TURQUOISE);
        bouton.setFont(POLICE_GRAS);
        bouton.setHorizontalTextPosition(SwingConstants.RIGHT);
        bouton.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return bouton;
    }

    // =================================================================
    // En-tête d'écran, cartes, zone d'erreur, champs
    // =================================================================

    /** En-tête d'écran : titre bleu pétrole 22 px, sous-titre gris, filet turquoise clair. */
    public static JPanel enTete(String titre, String sousTitre) {
        JPanel entete = new JPanel(new BorderLayout(0, 2));
        entete.setOpaque(false);
        entete.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, TURQUOISE_CLAIR),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)));
        JLabel t = new JLabel(titre);
        t.setFont(POLICE_TITRE);
        t.setForeground(BLEU_PETROLE);
        entete.add(t, BorderLayout.NORTH);
        if (sousTitre != null) {
            JLabel s = new JLabel(sousTitre);
            s.setFont(POLICE);
            s.setForeground(TEXTE_SECONDAIRE);
            entete.add(s, BorderLayout.SOUTH);
        }
        return entete;
    }

    /** Carte blanche à bordure claire et angles arrondis, pour regrouper un contenu. */
    public static JPanel carte(LayoutManager layout) {
        JPanel carte = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 14, 14));
                g2.setColor(BORDURE);
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1f, getHeight() - 1f, 14, 14));
                g2.dispose();
            }
        };
        carte.setOpaque(false);
        carte.setBackground(Color.WHITE);
        carte.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return carte;
    }

    /** Carte d'indicateur (fond turquoise clair) : libellé gris et valeur en gras colorée. */
    public static JPanel carteIndicateur(String libelle, JLabel valeur, Color couleur) {
        JPanel carte = carte(new GridLayout(2, 1, 0, 4));
        carte.setBackground(TURQUOISE_CLAIR);
        JLabel l = new JLabel(libelle);
        l.setFont(POLICE);
        l.setForeground(TEXTE_SECONDAIRE);
        valeur.setFont(POLICE_MONTANT);
        valeur.setForeground(couleur);
        carte.add(l);
        carte.add(valeur);
        return carte;
    }

    /** Zone d'erreur à placer près d'un champ : texte rouge, vide par défaut. */
    public static JLabel zoneErreur() {
        JLabel erreur = new JLabel(" ");
        erreur.setFont(POLICE);
        erreur.setForeground(ROUGE);
        return erreur;
    }

    /** Libellé de champ. */
    public static JLabel libelle(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(POLICE_LIBELLE);
        l.setForeground(TEXTE);
        return l;
    }

    /** Champ de saisie : police de la charte, bordure claire arrondie, turquoise au focus. */
    public static <T extends JComponent> T champ(T champ) {
        champ.setFont(POLICE_LIBELLE);
        champ.setForeground(TEXTE);
        if (champ instanceof JTextField texte) {
            Border normale = bordureChamp(BORDURE);
            Border focus = bordureChamp(TURQUOISE);
            texte.setBorder(normale);
            texte.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) { texte.setBorder(focus); }
                @Override public void focusLost(java.awt.event.FocusEvent e) { texte.setBorder(normale); }
            });
        } else if (champ instanceof JComboBox<?> combo) {
            combo.setBackground(Color.WHITE);
        }
        return champ;
    }

    private static Border bordureChamp(Color couleur) {
        return new ma.dental_ops.ui.view.component.RoundedLineBorder(couleur, 8);
    }

    /** Fond de la zone de travail et marges d'un écran. */
    public static JPanel zoneTravail() {
        JPanel zone = new JPanel(new BorderLayout(0, 14));
        zone.setBackground(FOND);
        zone.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        return zone;
    }

    // =================================================================
    // Tableaux et badges
    // =================================================================

    /** Style de tableau : en-tête bleu pétrole, lignes de 30 px, sélection turquoise clair. */
    public static JScrollPane tableau(JTable table) {
        table.setFont(POLICE);
        table.setForeground(TEXTE);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDURE);
        table.setSelectionBackground(TURQUOISE_CLAIR);
        table.setSelectionForeground(TEXTE);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader entete = table.getTableHeader();
        entete.setReorderingAllowed(false);
        entete.setPreferredSize(new Dimension(entete.getPreferredSize().width, 34));
        DefaultTableCellRenderer rendu = new DefaultTableCellRenderer();
        rendu.setBackground(BLEU_PETROLE);
        rendu.setForeground(Color.WHITE);
        rendu.setFont(POLICE_GRAS);
        rendu.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        entete.setDefaultRenderer((t, valeur, sel, focus, ligne, col) -> {
            rendu.setText(valeur == null ? "" : valeur.toString());
            return rendu;
        });

        DefaultTableCellRenderer cellule = new DefaultTableCellRenderer();
        cellule.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        table.setDefaultRenderer(Object.class, (t, valeur, sel, focus, ligne, col) -> {
            Component c = cellule.getTableCellRendererComponent(t, valeur, sel, false, ligne, col);
            ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return c;
        });

        JScrollPane defilement = new JScrollPane(table);
        defilement.setBorder(BorderFactory.createLineBorder(BORDURE));
        defilement.getViewport().setBackground(Color.WHITE);
        return defilement;
    }

    /** Aligne à droite des colonnes de montants. */
    public static void alignerADroite(JTable table, int... colonnes) {
        DefaultTableCellRenderer droite = new DefaultTableCellRenderer();
        droite.setHorizontalAlignment(SwingConstants.RIGHT);
        droite.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 12));
        for (int c : colonnes) {
            table.getColumnModel().getColumn(c).setCellRenderer((t, v, sel, focus, l, col) -> {
                JLabel label = (JLabel) droite.getTableCellRendererComponent(t, v, sel, false, l, col);
                label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 12));
                return label;
            });
        }
    }

    /** Couleur d'un statut : vert (positif), orange (en attente), rouge (annulé / absent), turquoise sinon. */
    public static Color couleurStatut(String statut) {
        if (statut == null) return TEXTE_SECONDAIRE;
        return switch (statut) {
            case "PAYEE", "PAYE", "CONFIRME", "TERMINE" -> VERT;
            // VALIDEE : facture figée, prête à encaisser (turquoise, par défaut)
            case "EN_ATTENTE", "PLANIFIE" -> ORANGE;
            case "ANNULE", "ANNULEE", "ABSENT" -> ROUGE;
            default -> TURQUOISE; // ARRIVE, EN_COURS…
        };
    }

    /** Libellé lisible d'un statut stocké en base. */
    public static String libelleStatut(String statut) {
        if (statut == null) return "";
        return switch (statut) {
            case "EN_ATTENTE" -> "En attente";
            case "PAYEE" -> "Payée";
            case "PAYE" -> "Payé";
            case "ANNULEE" -> "Annulée";
            case "ANNULE" -> "Annulé";
            case "VALIDEE" -> "Validée";
            case "PLANIFIE" -> "Planifié";
            case "CONFIRME" -> "Confirmé";
            case "TERMINE" -> "Terminé";
            case "ARRIVE" -> "Arrivé";
            case "EN_COURS" -> "En cours";
            case "ABSENT" -> "Absent";
            default -> statut;
        };
    }

    /** Badge de statut : pastille arrondie colorée (à poser sur la colonne Statut d'un tableau). */
    public static void badgeStatut(JTable table, int colonne) {
        table.getColumnModel().getColumn(colonne).setCellRenderer(new BadgeRenderer());
    }

    private static final class BadgeRenderer extends JComponent implements javax.swing.table.TableCellRenderer {
        private String texte = "";
        private Color couleur = TURQUOISE;
        private Color fond = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            String statut = valeur == null ? null : valeur.toString();
            texte = libelleStatut(statut);
            couleur = couleurStatut(statut);
            fond = selection ? table.getSelectionBackground() : table.getBackground();
            setFont(POLICE_GRAS.deriveFont(12f));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fond);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int largeur = fm.stringWidth(texte) + 20;
            int hauteur = fm.getHeight() + 4;
            int x = 8;
            int y = (getHeight() - hauteur) / 2;
            g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 38));
            g2.fill(new RoundRectangle2D.Float(x, y, largeur, hauteur, hauteur, hauteur));
            g2.setColor(couleur);
            g2.drawString(texte, x + 10, y + (hauteur - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
