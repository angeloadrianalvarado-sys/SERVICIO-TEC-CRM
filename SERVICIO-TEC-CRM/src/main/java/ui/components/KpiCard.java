package ui.components;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JLabel;
import javax.swing.JPanel;
import ui.theme.DesignTokens;

/**
 * Tarjeta KPI ejecutiva con ícono vectorial en contenedor semántico.
 */
public class KpiCard extends CardPanel {

    private final JLabel lblTitle;
    private final JLabel lblValue;
    private final JLabel lblSubtitle;

    public KpiCard(String title, String value, String subtitle, VectorIcon.Type iconType, Color iconBg, Color iconFg) {
        setLayout(new BorderLayout(DesignTokens.SPACE_16, 0));
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_16, DesignTokens.SPACE_20, DesignTokens.SPACE_16, DesignTokens.SPACE_20));

        JPanel iconBox = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), DesignTokens.RADIUS_MD, DesignTokens.RADIUS_MD));
                g2.dispose();
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(46, 46));
        iconBox.add(new JLabel(new VectorIcon(iconType, 22, iconFg)));

        JPanel iconWrapper = new JPanel(new BorderLayout());
        iconWrapper.setOpaque(false);
        iconWrapper.add(iconBox, BorderLayout.NORTH);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new javax.swing.BoxLayout(textCol, javax.swing.BoxLayout.Y_AXIS));

        lblTitle = new JLabel(title);
        lblTitle.setFont(DesignTokens.FONT_SMALL);
        lblTitle.setForeground(DesignTokens.COLOR_TEXT_SECONDARY);

        lblValue = new JLabel(value);
        lblValue.setFont(DesignTokens.FONT_KPI);
        lblValue.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);

        lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(DesignTokens.FONT_SMALL);
        lblSubtitle.setForeground(DesignTokens.COLOR_TEXT_MUTED);

        textCol.add(lblTitle);
        textCol.add(javax.swing.Box.createVerticalStrut(DesignTokens.SPACE_4));
        textCol.add(lblValue);
        textCol.add(javax.swing.Box.createVerticalStrut(DesignTokens.SPACE_4));
        textCol.add(lblSubtitle);

        add(textCol, BorderLayout.CENTER);
        add(iconWrapper, BorderLayout.EAST);
    }

    public void setMetric(String value, String subtitle) {
        lblValue.setText(value);
        lblSubtitle.setText(subtitle);
    }
}
