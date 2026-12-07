package ma.dental_ops.ui.view.charte;

import javax.swing.JPanel;
import java.awt.*;

/** Panneau arrondi (carte) : fond plein et bordure facultative. */
public class CartePanel extends JPanel {

    private final int arc;
    private Color fond;
    private final Color bordure;

    public CartePanel(int arc, Color fond, Color bordure) {
        this.arc = arc;
        this.fond = fond;
        this.bordure = bordure;
        setOpaque(false);
    }

    public void setFond(Color fond) {
        this.fond = fond;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fond);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (bordure != null) {
            g2.setColor(bordure);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
