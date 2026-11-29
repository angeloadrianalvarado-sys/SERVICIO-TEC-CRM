package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import ui.theme.DesignTokens;

/**
 * Contenedor tipo tarjeta Flat Design con borde fino y radio uniforme.
 */
public class CardPanel extends JPanel {

    private final int radius;
    private final Color backgroundColor;
    private final Color borderColor;

    public CardPanel() {
        this(DesignTokens.RADIUS_LG, DesignTokens.COLOR_SURFACE, DesignTokens.COLOR_BORDER);
    }

    public CardPanel(int radius, Color backgroundColor, Color borderColor) {
        this.radius = radius;
        this.backgroundColor = backgroundColor;
        this.borderColor = borderColor;
        setOpaque(false);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_20));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double w = getWidth() - 1.0;
        double h = getHeight() - 1.0;
        Shape shape = new RoundRectangle2D.Double(0.5, 0.5, w, h, radius, radius);

        g2.setColor(backgroundColor);
        g2.fill(shape);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
