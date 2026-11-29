package ui.components;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import ui.theme.DesignTokens;

/**
 * Tabla estilizada sin bordes verticales ruidosos y con altura de fila confortable.
 */
public class ModernTable extends JTable {

    public ModernTable(DefaultTableModel model) {
        super(model);
        setFont(DesignTokens.FONT_BODY);
        setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        setBackground(DesignTokens.COLOR_SURFACE);
        setRowHeight(DesignTokens.TABLE_ROW_HEIGHT);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(DesignTokens.COLOR_BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setSelectionBackground(DesignTokens.BLUE_50);
        setSelectionForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        setFillsViewportHeight(true);
        setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JTableHeader header = getTableHeader();
        header.setFont(DesignTokens.FONT_BODY_BOLD);
        header.setForeground(DesignTokens.COLOR_TEXT_SECONDARY);
        header.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DesignTokens.COLOR_BORDER));

        DefaultTableCellRenderer baseRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setBorder(DesignTokens.emptyPadding(0, DesignTokens.SPACE_12, 0, DesignTokens.SPACE_12));
                if (!isSelected) {
                    label.setBackground(row % 2 == 0 ? DesignTokens.COLOR_SURFACE : DesignTokens.COLOR_SURFACE_SUBTLE);
                }
                return label;
            }
        };
        setDefaultRenderer(Object.class, baseRenderer);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }

    public static JScrollPane wrapInScroll(ModernTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(DesignTokens.COLOR_BORDER, 1));
        scroll.getViewport().setBackground(DesignTokens.COLOR_SURFACE);
        return scroll;
    }

    /**
     * Renderizador de celda con StatusBadge para estados, niveles CRM y stock.
     */
    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        private final BadgeMapper mapper;

        @FunctionalInterface
        public interface BadgeMapper {
            StatusBadge.Tone mapTone(String text);
        }

        public BadgeCellRenderer(BadgeMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value != null ? value.toString() : "";
            JPanel cell = new JPanel(new GridBagLayout());
            cell.setBackground(isSelected ? table.getSelectionBackground()
                    : (row % 2 == 0 ? DesignTokens.COLOR_SURFACE : DesignTokens.COLOR_SURFACE_SUBTLE));
            cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, DesignTokens.COLOR_BORDER));
            cell.add(new StatusBadge(text, mapper.mapTone(text)));
            return cell;
        }
    }
}
