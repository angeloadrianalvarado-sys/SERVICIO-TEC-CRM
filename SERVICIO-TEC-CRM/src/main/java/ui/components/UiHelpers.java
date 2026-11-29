package ui.components;

import enums.EstadoOrden;
import enums.NivelCliente;
import java.awt.*;
import javax.swing.*;
import ui.theme.DesignTokens;

/**
 * Helpers compartidos para encabezados, diálogos, combos y mapeo uniforme de badges.
 */
public final class UiHelpers {

    private UiHelpers() {}

    public static StatusBadge.Tone toneForEstado(String estadoDesc) {
        if (estadoDesc == null) return StatusBadge.Tone.NEUTRAL;
        String up = estadoDesc.toUpperCase();
        if (up.contains("ENTREGADO")) return StatusBadge.Tone.SUCCESS;
        if (up.contains("LISTO")) return StatusBadge.Tone.INFO;
        if (up.contains("ESPERA")) return StatusBadge.Tone.WARNING;
        if (up.contains("CANCELADO")) return StatusBadge.Tone.DANGER;
        if (up.contains("DIAGN") || up.contains("REPARAC")) return StatusBadge.Tone.INFO;
        return StatusBadge.Tone.NEUTRAL;
    }

    public static StatusBadge.Tone toneForEstado(EstadoOrden estado) {
        return estado == null ? StatusBadge.Tone.NEUTRAL : toneForEstado(estado.getDescripcion());
    }

    public static StatusBadge.Tone toneForNivel(NivelCliente nivel) {
        if (nivel == null) return StatusBadge.Tone.NEUTRAL;
        return switch (nivel) {
            case VIP -> StatusBadge.Tone.WARNING;
            case FRECUENTE -> StatusBadge.Tone.INFO;
            case REGULAR -> StatusBadge.Tone.NEUTRAL;
        };
    }

    public static StatusBadge.Tone toneForNivelText(String text) {
        if (text == null) return StatusBadge.Tone.NEUTRAL;
        String up = text.toUpperCase();
        if (up.contains("VIP")) return StatusBadge.Tone.WARNING;
        if (up.contains("FRECUENTE")) return StatusBadge.Tone.INFO;
        return StatusBadge.Tone.NEUTRAL;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(DesignTokens.FONT_BODY);
        combo.setBackground(DesignTokens.COLOR_SURFACE);
        combo.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(220, DesignTokens.INPUT_HEIGHT));
        combo.setBorder(BorderFactory.createLineBorder(DesignTokens.COLOR_BORDER_INPUT, 1));
    }

    public static JPanel createPageHeader(String title, String subtitle, JComponent... rightActions) {
        JPanel header = new JPanel(new BorderLayout(DesignTokens.SPACE_16, 0));
        header.setOpaque(false);
        header.setBorder(DesignTokens.emptyPadding(0, 0, DesignTokens.SPACE_16, 0));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(DesignTokens.FONT_H1);
        lblTitle.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(DesignTokens.FONT_BODY);
        lblSub.setForeground(DesignTokens.COLOR_TEXT_SECONDARY);

        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(DesignTokens.SPACE_4));
        titles.add(lblSub);
        header.add(titles, BorderLayout.CENTER);

        if (rightActions != null && rightActions.length > 0) {
            JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_8, 0));
            actionsPanel.setOpaque(false);
            for (JComponent comp : rightActions) {
                actionsPanel.add(comp);
            }
            header.add(actionsPanel, BorderLayout.EAST);
        }
        return header;
    }

    public static JPanel createSectionHeader(String title, JComponent rightComponent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(DesignTokens.emptyPadding(0, 0, DesignTokens.SPACE_12, 0));
        JLabel lbl = new JLabel(title);
        lbl.setFont(DesignTokens.FONT_H2);
        lbl.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        p.add(lbl, BorderLayout.WEST);
        if (rightComponent != null) {
            p.add(rightComponent, BorderLayout.EAST);
        }
        return p;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(DesignTokens.FONT_BODY_BOLD);
        lbl.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        return lbl;
    }

    public static void showInfo(Component parent, String title, String msg) {
        JOptionPane.showMessageDialog(parent, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String title, String msg) {
        JOptionPane.showMessageDialog(parent, msg, title, JOptionPane.ERROR_MESSAGE);
    }

    public static String formatMoney(double amount) {
        return String.format("S/ %.2f", amount);
    }
}
