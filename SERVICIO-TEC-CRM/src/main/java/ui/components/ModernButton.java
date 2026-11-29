package ui.components;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import javax.swing.JButton;
import ui.theme.DesignTokens;

/**
 * Botón accesible con estados Hover, Pressed, Focus visible y variantes semánticas.
 */
public class ModernButton extends JButton {

    public enum Variant {
        PRIMARY,
        ACCENT,
        SECONDARY,
        OUTLINE,
        DANGER
    }

    private final Variant variant;
    private boolean hovered = false;
    private boolean pressed = false;

    public ModernButton(String text, Variant variant) {
        this(text, null, variant);
    }

    public ModernButton(String text, Icon icon, Variant variant) {
        super(text, icon);
        this.variant = variant;

        setFont(DesignTokens.FONT_BODY_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(DesignTokens.SPACE_8);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_8, DesignTokens.SPACE_16, DesignTokens.SPACE_8, DesignTokens.SPACE_16));

        Dimension pref = getPreferredSize();
        setPreferredSize(new Dimension(Math.max(pref.width, 96), DesignTokens.BUTTON_HEIGHT));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    hovered = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    pressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    private Color resolveBackground() {
        if (!isEnabled()) {
            return DesignTokens.SLATE_200;
        }
        return switch (variant) {
            case PRIMARY -> pressed ? DesignTokens.BLUE_900 : (hovered ? DesignTokens.COLOR_PRIMARY_HOVER : DesignTokens.COLOR_PRIMARY);
            case ACCENT -> pressed ? DesignTokens.ORANGE_700 : (hovered ? DesignTokens.COLOR_ACCENT_HOVER : DesignTokens.COLOR_ACCENT);
            case SECONDARY -> pressed ? DesignTokens.SLATE_200 : (hovered ? DesignTokens.BLUE_100 : DesignTokens.COLOR_MUTED);
            case OUTLINE -> pressed ? DesignTokens.SLATE_200 : (hovered ? DesignTokens.SLATE_50 : DesignTokens.COLOR_SURFACE);
            case DANGER -> pressed ? DesignTokens.RED_800 : (hovered ? DesignTokens.RED_800 : DesignTokens.DANGER_SOLID);
        };
    }

    private Color resolveForeground() {
        if (!isEnabled()) {
            return DesignTokens.SLATE_500;
        }
        return switch (variant) {
            case PRIMARY, ACCENT, DANGER -> DesignTokens.COLOR_TEXT_ON_PRIMARY;
            case SECONDARY -> DesignTokens.COLOR_PRIMARY;
            case OUTLINE -> DesignTokens.COLOR_TEXT_PRIMARY;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double w = getWidth() - 1.0;
        double h = getHeight() - 1.0;
        Shape rect = new RoundRectangle2D.Double(0.5, 0.5, w, h, DesignTokens.RADIUS_SM, DesignTokens.RADIUS_SM);

        g2.setColor(resolveBackground());
        g2.fill(rect);

        if (variant == Variant.OUTLINE) {
            g2.setColor(isFocusOwner() ? DesignTokens.COLOR_BORDER_FOCUS : DesignTokens.COLOR_BORDER_INPUT);
            g2.setStroke(new BasicStroke(isFocusOwner() ? 1.8f : 1f));
            g2.draw(rect);
        } else if (isFocusOwner()) {
            g2.setColor(DesignTokens.SLATE_900);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(rect);
        }

        g2.dispose();
        setForeground(resolveForeground());
        super.paintComponent(g);
    }
}
