package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import ui.theme.DesignTokens;

/**
 * Etiqueta tipo pill semántica para estados de orden, niveles CRM y stock.
 */
public class StatusBadge extends JLabel {

    public enum Tone {
        INFO,
        SUCCESS,
        WARNING,
        DANGER,
        NEUTRAL
    }

    private Tone tone;

    public StatusBadge(String text, Tone tone) {
        super(text, SwingConstants.CENTER);
        this.tone = tone;
        setFont(DesignTokens.FONT_BADGE);
        setOpaque(false);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_4, DesignTokens.SPACE_12, DesignTokens.SPACE_4, DesignTokens.SPACE_12));
    }

    public void setBadge(String text, Tone tone) {
        setText(text);
        this.tone = tone;
        repaint();
    }

    private Color bg() {
        return switch (tone) {
            case SUCCESS -> DesignTokens.SUCCESS_BG;
            case WARNING -> DesignTokens.WARNING_BG;
            case DANGER -> DesignTokens.DANGER_BG;
            case INFO -> DesignTokens.INFO_BG;
            case NEUTRAL -> DesignTokens.SLATE_100;
        };
    }

    private Color fg() {
        return switch (tone) {
            case SUCCESS -> DesignTokens.SUCCESS_FG;
            case WARNING -> DesignTokens.WARNING_FG;
            case DANGER -> DesignTokens.DANGER_FG;
            case INFO -> DesignTokens.INFO_FG;
            case NEUTRAL -> DesignTokens.SLATE_700;
        };
    }

    private Color borderCol() {
        return switch (tone) {
            case SUCCESS -> DesignTokens.SUCCESS_BORDER;
            case WARNING -> DesignTokens.WARNING_BORDER;
            case DANGER -> DesignTokens.DANGER_BORDER;
            case INFO -> DesignTokens.INFO_BORDER;
            case NEUTRAL -> DesignTokens.SLATE_300;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double w = getWidth() - 1.0;
        double h = getHeight() - 1.0;
        Shape pill = new RoundRectangle2D.Double(0.5, 0.5, w, h, h, h);

        g2.setColor(bg());
        g2.fill(pill);
        g2.setColor(borderCol());
        g2.setStroke(new BasicStroke(1f));
        g2.draw(pill);

        g2.dispose();
        setForeground(fg());
        super.paintComponent(g);
    }
}
