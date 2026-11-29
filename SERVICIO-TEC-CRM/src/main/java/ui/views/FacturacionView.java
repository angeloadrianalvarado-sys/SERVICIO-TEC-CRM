package ui.views;

import enums.MetodoPago;
import enums.TipoComprobante;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Comprobante;
import modelo.OrdenServicio;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;

/**
 * Vista de Caja, Liquidación Fiscal (Boleta / Factura) e historial de comprobantes.
 */
public class FacturacionView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final JComboBox<String> cboOrdenPendiente;
    private final JComboBox<TipoComprobante> cboTipoComp;
    private final JComboBox<MetodoPago> cboMetodoPago;
    private final JLabel lblResumenCliente;
    private final JLabel lblSubtotal;
    private final JLabel lblDescuento;
    private final JLabel lblTotal;
    private final JTextArea txtComprobante;
    private final DefaultTableModel historialModel;

    public FacturacionView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        add(UiHelpers.createPageHeader(
                "Facturación y Liquidación Fiscal",
                "Emisión de Boletas y Facturas con descuento automático CRM y desglose de IGV (18%)",
                new ModernButton("Actualizar", new VectorIcon(VectorIcon.Type.REFRESH, 16, DesignTokens.COLOR_TEXT_PRIMARY), ModernButton.Variant.OUTLINE) {{
                    addActionListener(e -> refresh());
                }}
        ), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Columna izquierda: Formulario de liquidación
        CardPanel cardCaja = new CardPanel();
        cardCaja.setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        cardCaja.add(UiHelpers.createSectionHeader("Liquidar Orden en Caja", null), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        cboOrdenPendiente = new JComboBox<>();
        UiHelpers.styleCombo(cboOrdenPendiente);
        cboOrdenPendiente.addActionListener(e -> actualizarPreviewOrden());

        cboTipoComp = new JComboBox<>(TipoComprobante.values());
        UiHelpers.styleCombo(cboTipoComp);
        cboTipoComp.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof TipoComprobante tc) setText(tc.getDescripcion());
                return this;
            }
        });

        cboMetodoPago = new JComboBox<>(MetodoPago.values());
        UiHelpers.styleCombo(cboMetodoPago);
        cboMetodoPago.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof MetodoPago mp) setText(mp.getNombre());
                return this;
            }
        });

        addRow(form, "Orden de Servicio Pendiente", cboOrdenPendiente);
        addRow(form, "Tipo de Comprobante", cboTipoComp);
        addRow(form, "Método de Pago", cboMetodoPago);

        // Caja de resumen de montos
        JPanel resumenBox = new JPanel();
        resumenBox.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        resumenBox.setLayout(new BoxLayout(resumenBox, BoxLayout.Y_AXIS));
        resumenBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignTokens.COLOR_BORDER, 1),
                DesignTokens.emptyPadding(DesignTokens.SPACE_16)
        ));
        resumenBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblResumenCliente = new JLabel("Seleccione una orden para calcular");
        lblResumenCliente.setFont(DesignTokens.FONT_BODY_BOLD);
        lblResumenCliente.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);

        lblSubtotal = new JLabel("Subtotal Base: S/ 0.00");
        lblSubtotal.setFont(DesignTokens.FONT_BODY);
        lblDescuento = new JLabel("Descuento CRM: -S/ 0.00");
        lblDescuento.setFont(DesignTokens.FONT_BODY);
        lblDescuento.setForeground(DesignTokens.SUCCESS_FG);
        lblTotal = new JLabel("TOTAL A PAGAR: S/ 0.00");
        lblTotal.setFont(DesignTokens.FONT_H2);
        lblTotal.setForeground(DesignTokens.COLOR_PRIMARY);

        resumenBox.add(lblResumenCliente);
        resumenBox.add(Box.createVerticalStrut(DesignTokens.SPACE_8));
        resumenBox.add(lblSubtotal);
        resumenBox.add(Box.createVerticalStrut(DesignTokens.SPACE_4));
        resumenBox.add(lblDescuento);
        resumenBox.add(Box.createVerticalStrut(DesignTokens.SPACE_8));
        resumenBox.add(lblTotal);
        form.add(resumenBox);
        form.add(Box.createVerticalStrut(DesignTokens.SPACE_16));

        ModernButton btnEmitir = new ModernButton("Emitir Comprobante y Liquidar", new VectorIcon(VectorIcon.Type.RECEIPT, 16, DesignTokens.WHITE), ModernButton.Variant.ACCENT);
        btnEmitir.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEmitir.addActionListener(e -> emitirComprobanteSeleccionado());
        form.add(btnEmitir);

        cardCaja.add(form, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, DesignTokens.SPACE_16);
        grid.add(cardCaja, gbc);

        // Columna derecha: Visor del comprobante + Tabla histórica
        JPanel rightCol = new JPanel(new BorderLayout(0, DesignTokens.SPACE_16));
        rightCol.setOpaque(false);

        CardPanel cardPreview = new CardPanel();
        cardPreview.setLayout(new BorderLayout());
        cardPreview.add(UiHelpers.createSectionHeader("Vista Previa de Comprobante Impreso", null), BorderLayout.NORTH);

        txtComprobante = new JTextArea("Emita o seleccione un comprobante para visualizar su formato oficial.");
        txtComprobante.setFont(DesignTokens.FONT_MONO);
        txtComprobante.setEditable(false);
        txtComprobante.setBackground(DesignTokens.SLATE_50);
        txtComprobante.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_12));
        JScrollPane scrollComp = new JScrollPane(txtComprobante);
        scrollComp.setBorder(BorderFactory.createLineBorder(DesignTokens.COLOR_BORDER, 1));
        cardPreview.add(scrollComp, BorderLayout.CENTER);
        cardPreview.setPreferredSize(new Dimension(400, 260));

        CardPanel cardHist = new CardPanel();
        cardHist.setLayout(new BorderLayout());
        cardHist.add(UiHelpers.createSectionHeader("Comprobantes Emitidos", null), BorderLayout.NORTH);

        historialModel = new DefaultTableModel(new String[]{"N° Serie", "Tipo", "Fecha", "Orden", "Método Pago", "Total"}, 0);
        ModernTable tablaHist = new ModernTable(historialModel);
        tablaHist.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaHist.getSelectedRow() >= 0) {
                String serie = historialModel.getValueAt(tablaHist.getSelectedRow(), 0).toString();
                servicio.getComprobantes().stream()
                        .filter(c -> c.getNumeroSerie().equals(serie))
                        .findFirst()
                        .ifPresent(c -> txtComprobante.setText(c.generarDetalleImpreso()));
            }
        });
        cardHist.add(ModernTable.wrapInScroll(tablaHist), BorderLayout.CENTER);

        rightCol.add(cardPreview, BorderLayout.NORTH);
        rightCol.add(cardHist, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(rightCol, gbc);

        add(grid, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        cboOrdenPendiente.removeAllItems();
        for (OrdenServicio o : servicio.listarOrdenesActivas()) {
            String cli = o.getCliente() != null ? o.getCliente().getNombre() : "Sin cliente";
            cboOrdenPendiente.addItem(o.getCodigo() + " - " + cli + " (" + UiHelpers.formatMoney(o.calcularTotal()) + ")");
        }
        actualizarPreviewOrden();

        historialModel.setRowCount(0);
        for (Comprobante c : servicio.getComprobantes()) {
            historialModel.addRow(new Object[]{
                    c.getNumeroSerie(),
                    c.obtenerTipoComprobante().getDescripcion(),
                    c.getFechaEmision(),
                    c.getOrden() != null ? c.getOrden().getCodigo() : "-",
                    c.getMetodoPago().getNombre(),
                    UiHelpers.formatMoney(c.getTotal())
            });
        }
    }

    private void actualizarPreviewOrden() {
        if (cboOrdenPendiente.getSelectedItem() == null) {
            lblResumenCliente.setText("No hay órdenes pendientes de liquidación");
            lblSubtotal.setText("Subtotal Base: S/ 0.00");
            lblDescuento.setText("Descuento CRM: -S/ 0.00");
            lblTotal.setText("TOTAL A PAGAR: S/ 0.00");
            return;
        }
        String cod = cboOrdenPendiente.getSelectedItem().toString().split(" - ")[0].trim();
        OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
        if (o != null) {
            String nivel = o.getCliente() != null ? o.getCliente().getNivel().getEtiqueta() : "Regular";
            lblResumenCliente.setText(o.getCliente().getNombre() + " — Nivel: " + nivel);
            lblSubtotal.setText("Subtotal Base: " + UiHelpers.formatMoney(o.calcularSubtotal()));
            lblDescuento.setText("Descuento CRM: -" + UiHelpers.formatMoney(o.obtenerMontoDescuento()));
            lblTotal.setText("TOTAL A PAGAR: " + UiHelpers.formatMoney(o.calcularTotal()));
        }
    }

    private void emitirComprobanteSeleccionado() {
        if (cboOrdenPendiente.getSelectedItem() == null) {
            UiHelpers.showError(this, "Sin Órdenes", "No hay órdenes activas seleccionadas para facturar.");
            return;
        }
        String cod = cboOrdenPendiente.getSelectedItem().toString().split(" - ")[0].trim();
        OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
        TipoComprobante tipo = (TipoComprobante) cboTipoComp.getSelectedItem();
        MetodoPago metodo = (MetodoPago) cboMetodoPago.getSelectedItem();

        Comprobante comp = servicio.emitirComprobante(o, tipo, metodo);
        if (comp != null) {
            txtComprobante.setText(comp.generarDetalleImpreso());
            refresh();
            UiHelpers.showInfo(this, "Comprobante Emitido",
                    "Se emitió " + comp.getNumeroSerie() + " por " + UiHelpers.formatMoney(comp.getTotal()) + " y se cerró la orden.");
        } else {
            UiHelpers.showError(this, "Error de Emisión", "No se pudo emitir el comprobante para esta orden.");
        }
    }

    private void addRow(JPanel container, String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, DesignTokens.SPACE_4));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        p.add(UiHelpers.createFieldLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        container.add(p);
        container.add(Box.createVerticalStrut(DesignTokens.SPACE_12));
    }
}
