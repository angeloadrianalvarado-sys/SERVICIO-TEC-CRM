package ui.components;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Iconos vectoriales limpios dibujados con Java2D (sin emojis).
 */
public class VectorIcon implements Icon {

    public enum Type {
        DASHBOARD,
        USERS,
        WRENCH,
        PACKAGE,
        CLIPBOARD,
        RECEIPT,
        SEARCH,
        DATABASE,
        PLUS,
        CHECK,
        ALERT,
        REFRESH,
        TERMINAL,
        LAPTOP,
        CHART
    }

    private final Type type;
    private final int size;
    private final Color color;

    public VectorIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        g2.setColor(color);

        float strokeW = Math.max(1.5f, size / 11f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double s = size;
        switch (type) {
            case DASHBOARD -> {
                double m = s * 0.14;
                double box = s * 0.30;
                double g2p = s * 0.56;
                g2.draw(new RoundRectangle2D.Double(m, m, box, box, 3, 3));
                g2.draw(new RoundRectangle2D.Double(g2p, m, box, box, 3, 3));
                g2.draw(new RoundRectangle2D.Double(m, g2p, box, box, 3, 3));
                g2.draw(new RoundRectangle2D.Double(g2p, g2p, box, box, 3, 3));
            }
            case USERS -> {
                g2.draw(new Ellipse2D.Double(s * 0.25, s * 0.16, s * 0.32, s * 0.32));
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.12, s * 0.84);
                p.quadTo(s * 0.12, s * 0.58, s * 0.41, s * 0.58);
                p.quadTo(s * 0.70, s * 0.58, s * 0.70, s * 0.84);
                g2.draw(p);
                Path2D p2 = new Path2D.Double();
                p2.moveTo(s * 0.70, s * 0.24);
                p2.quadTo(s * 0.85, s * 0.32, s * 0.74, s * 0.48);
                p2.moveTo(s * 0.74, s * 0.60);
                p2.quadTo(s * 0.90, s * 0.64, s * 0.90, s * 0.84);
                g2.draw(p2);
            }
            case WRENCH -> {
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.22, s * 0.78);
                p.lineTo(s * 0.58, s * 0.42);
                p.moveTo(s * 0.54, s * 0.20);
                p.quadTo(s * 0.78, s * 0.14, s * 0.84, s * 0.34);
                p.lineTo(s * 0.68, s * 0.36);
                p.lineTo(s * 0.64, s * 0.48);
                p.lineTo(s * 0.78, s * 0.50);
                p.quadTo(s * 0.62, s * 0.66, s * 0.48, s * 0.52);
                g2.draw(p);
            }
            case PACKAGE -> {
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.50, s * 0.12);
                p.lineTo(s * 0.86, s * 0.30);
                p.lineTo(s * 0.86, s * 0.70);
                p.lineTo(s * 0.50, s * 0.88);
                p.lineTo(s * 0.14, s * 0.70);
                p.lineTo(s * 0.14, s * 0.30);
                p.closePath();
                p.moveTo(s * 0.14, s * 0.30);
                p.lineTo(s * 0.50, s * 0.48);
                p.lineTo(s * 0.86, s * 0.30);
                p.moveTo(s * 0.50, s * 0.48);
                p.lineTo(s * 0.50, s * 0.88);
                g2.draw(p);
            }
            case CLIPBOARD -> {
                g2.draw(new RoundRectangle2D.Double(s * 0.20, s * 0.20, s * 0.60, s * 0.68, 4, 4));
                g2.draw(new RoundRectangle2D.Double(s * 0.35, s * 0.12, s * 0.30, s * 0.14, 3, 3));
                g2.draw(new Line2D.Double(s * 0.32, s * 0.45, s * 0.68, s * 0.45));
                g2.draw(new Line2D.Double(s * 0.32, s * 0.60, s * 0.68, s * 0.60));
                g2.draw(new Line2D.Double(s * 0.32, s * 0.74, s * 0.54, s * 0.74));
            }
            case RECEIPT -> {
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.22, s * 0.14);
                p.lineTo(s * 0.78, s * 0.14);
                p.lineTo(s * 0.78, s * 0.86);
                p.lineTo(s * 0.64, s * 0.78);
                p.lineTo(s * 0.50, s * 0.86);
                p.lineTo(s * 0.36, s * 0.78);
                p.lineTo(s * 0.22, s * 0.86);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Double(s * 0.34, s * 0.36, s * 0.66, s * 0.36));
                g2.draw(new Line2D.Double(s * 0.34, s * 0.52, s * 0.66, s * 0.52));
                g2.draw(new Line2D.Double(s * 0.34, s * 0.66, s * 0.52, s * 0.66));
            }
            case SEARCH -> {
                g2.draw(new Ellipse2D.Double(s * 0.16, s * 0.16, s * 0.52, s * 0.52));
                g2.draw(new Line2D.Double(s * 0.61, s * 0.61, s * 0.86, s * 0.86));
            }
            case DATABASE -> {
                g2.draw(new Ellipse2D.Double(s * 0.18, s * 0.14, s * 0.64, s * 0.22));
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.18, s * 0.25);
                p.lineTo(s * 0.18, s * 0.75);
                p.quadTo(s * 0.50, s * 0.90, s * 0.82, s * 0.75);
                p.lineTo(s * 0.82, s * 0.25);
                p.moveTo(s * 0.18, s * 0.50);
                p.quadTo(s * 0.50, s * 0.64, s * 0.82, s * 0.50);
                g2.draw(p);
            }
            case PLUS -> {
                g2.draw(new Line2D.Double(s * 0.50, s * 0.20, s * 0.50, s * 0.80));
                g2.draw(new Line2D.Double(s * 0.20, s * 0.50, s * 0.80, s * 0.50));
            }
            case CHECK -> {
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.20, s * 0.52);
                p.lineTo(s * 0.42, s * 0.74);
                p.lineTo(s * 0.82, s * 0.28);
                g2.draw(p);
            }
            case ALERT -> {
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.50, s * 0.14);
                p.lineTo(s * 0.88, s * 0.82);
                p.lineTo(s * 0.12, s * 0.82);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Double(s * 0.50, s * 0.40, s * 0.50, s * 0.58));
                g2.draw(new Line2D.Double(s * 0.50, s * 0.70, s * 0.50, s * 0.71));
            }
            case REFRESH -> {
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.78, s * 0.34);
                p.quadTo(s * 0.66, s * 0.16, s * 0.46, s * 0.18);
                p.quadTo(s * 0.18, s * 0.22, s * 0.18, s * 0.52);
                p.quadTo(s * 0.18, s * 0.80, s * 0.50, s * 0.82);
                p.quadTo(s * 0.74, s * 0.82, s * 0.82, s * 0.62);
                g2.draw(p);
                g2.draw(new Line2D.Double(s * 0.64, s * 0.34, s * 0.80, s * 0.34));
                g2.draw(new Line2D.Double(s * 0.80, s * 0.18, s * 0.80, s * 0.34));
            }
            case TERMINAL -> {
                g2.draw(new RoundRectangle2D.Double(s * 0.12, s * 0.18, s * 0.76, s * 0.64, 4, 4));
                Path2D p = new Path2D.Double();
                p.moveTo(s * 0.28, s * 0.38);
                p.lineTo(s * 0.42, s * 0.50);
                p.lineTo(s * 0.28, s * 0.62);
                g2.draw(p);
                g2.draw(new Line2D.Double(s * 0.50, s * 0.62, s * 0.70, s * 0.62));
            }
            case LAPTOP -> {
                g2.draw(new RoundRectangle2D.Double(s * 0.20, s * 0.20, s * 0.60, s * 0.44, 3, 3));
                g2.draw(new Line2D.Double(s * 0.10, s * 0.74, s * 0.90, s * 0.74));
            }
            case CHART -> {
                g2.draw(new Line2D.Double(s * 0.16, s * 0.84, s * 0.86, s * 0.84));
                g2.draw(new Line2D.Double(s * 0.26, s * 0.84, s * 0.26, s * 0.54));
                g2.draw(new Line2D.Double(s * 0.50, s * 0.84, s * 0.50, s * 0.30));
                g2.draw(new Line2D.Double(s * 0.74, s * 0.84, s * 0.74, s * 0.44));
            }
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
