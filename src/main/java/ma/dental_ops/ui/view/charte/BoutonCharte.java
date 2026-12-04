package ma.dental_ops.ui.view.charte;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Bouton arrondi de la charte : principal (turquoise), secondaire (contour) ou danger (rouge). */
public class BoutonCharte extends JButton {

    public enum Style { PRINCIPAL, SECONDAIRE, DANGER }

    private final Style style;
    private boolean survol;

    public BoutonCharte(String texte, IconeCharte.Type icone, Style style) {
        super(texte);
        this.style = style;
        setFont(Charte.TEXTE_GRAS);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setIconTextGap(8);
        if (icone != null) {
            setIcon(new IconeCharte(icone, 16, style == Style.SECONDAIRE ? Charte.PETROLE : Charte.BLANC));
        }
        setForeground(style == Style.SECONDAIRE ? Charte.PETROLE : Charte.BLANC);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                survol = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                survol = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        Color fond;
        Color contour = null;
        switch (style) {
            case PRINCIPAL -> fond = !isEnabled() ? Charte.BORDURE : survol ? Charte.TURQUOISE_FONCE : Charte.TURQUOISE;
            case DANGER -> fond = !isEnabled() ? Charte.BORDURE : survol ? Charte.ROUGE.darker() : Charte.ROUGE;
            default -> {
                fond = survol && isEnabled() ? Charte.TURQUOISE_CLAIR : Charte.BLANC;
                contour = Charte.BORDURE;
            }
        }
        g2.setColor(fond);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        if (contour != null) {
            g2.setColor(contour);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        }
        g2.dispose();
        setForeground(!isEnabled() && style == Style.SECONDAIRE ? Charte.BORDURE
                : style == Style.SECONDAIRE ? Charte.PETROLE : Charte.BLANC);
        super.paintComponent(g);
    }
}
