package ma.dental_ops.ui.view.charte;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Petites icônes vectorielles au trait, dessinées à la taille voulue. */
public class IconeCharte implements Icon {

    public enum Type { CALENDRIER, UTILISATEURS, PLUS, CRAYON, CLE, ALIMENTATION, REGLAGES, RECHERCHE, CHEVRON_GAUCHE, CHEVRON_DROITE, CORBEILLE, BATIMENT, HORLOGE }

    private final Type type;
    private final int taille;
    private final Color couleur;

    public IconeCharte(Type type, int taille, Color couleur) {
        this.type = type;
        this.taille = taille;
        this.couleur = couleur;
    }

    @Override
    public int getIconWidth() {
        return taille;
    }

    @Override
    public int getIconHeight() {
        return taille;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        double s = taille / 24.0;
        g2.scale(s, s);
        g2.setColor(couleur);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case CALENDRIER -> {
                g2.draw(new RoundRectangle2D.Double(3, 5, 18, 16, 4, 4));
                g2.drawLine(3, 10, 21, 10);
                g2.drawLine(8, 3, 8, 7);
                g2.drawLine(16, 3, 16, 7);
                g2.fillRect(7, 13, 3, 3);
                g2.fillRect(14, 13, 3, 3);
            }
            case UTILISATEURS -> {
                g2.draw(new Ellipse2D.Double(5, 4, 7, 7));
                g2.draw(new Arc2D.Double(2, 13, 13, 12, 0, 180, Arc2D.OPEN));
                g2.draw(new Ellipse2D.Double(14, 6, 5, 5));
                g2.draw(new Arc2D.Double(13, 14, 9, 9, 0, 180, Arc2D.OPEN));
            }
            case PLUS -> {
                g2.drawLine(12, 5, 12, 19);
                g2.drawLine(5, 12, 19, 12);
            }
            case CRAYON -> {
                Path2D p = new Path2D.Double();
                p.moveTo(4, 20);
                p.lineTo(5, 15);
                p.lineTo(16, 4);
                p.lineTo(20, 8);
                p.lineTo(9, 19);
                p.closePath();
                g2.draw(p);
                g2.drawLine(14, 6, 18, 10);
            }
            case CLE -> {
                g2.draw(new Ellipse2D.Double(3, 9, 8, 8));
                g2.drawLine(11, 13, 21, 13);
                g2.drawLine(17, 13, 17, 17);
                g2.drawLine(20, 13, 20, 16);
            }
            case ALIMENTATION -> {
                g2.draw(new Arc2D.Double(4, 5, 16, 16, 125, 290, Arc2D.OPEN));
                g2.drawLine(12, 3, 12, 12);
            }
            case REGLAGES -> {
                g2.draw(new Ellipse2D.Double(8.5, 8.5, 7, 7));
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    g2.drawLine((int) Math.round(12 + Math.cos(a) * 6.5), (int) Math.round(12 + Math.sin(a) * 6.5),
                            (int) Math.round(12 + Math.cos(a) * 9.5), (int) Math.round(12 + Math.sin(a) * 9.5));
                }
            }
            case RECHERCHE -> {
                g2.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g2.drawLine(15, 15, 20, 20);
            }
            case CHEVRON_GAUCHE -> {
                g2.drawLine(15, 5, 8, 12);
                g2.drawLine(8, 12, 15, 19);
            }
            case CHEVRON_DROITE -> {
                g2.drawLine(9, 5, 16, 12);
                g2.drawLine(16, 12, 9, 19);
            }
            case CORBEILLE -> {
                g2.drawLine(4, 7, 20, 7);
                g2.drawLine(9, 7, 10, 4);
                g2.drawLine(10, 4, 14, 4);
                g2.drawLine(14, 4, 15, 7);
                g2.draw(new RoundRectangle2D.Double(6, 7, 12, 14, 3, 3));
                g2.drawLine(10, 11, 10, 17);
                g2.drawLine(14, 11, 14, 17);
            }
            case BATIMENT -> {
                g2.draw(new RoundRectangle2D.Double(4, 4, 16, 17, 3, 3));
                g2.drawLine(9, 21, 9, 16);
                g2.drawLine(15, 21, 15, 16);
                g2.drawLine(9, 16, 15, 16);
                g2.fillRect(8, 8, 2, 2);
                g2.fillRect(14, 8, 2, 2);
                g2.fillRect(8, 12, 2, 2);
                g2.fillRect(14, 12, 2, 2);
            }
            case HORLOGE -> {
                g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g2.drawLine(12, 7, 12, 12);
                g2.drawLine(12, 12, 16, 14);
            }
        }
        g2.dispose();
    }
}
