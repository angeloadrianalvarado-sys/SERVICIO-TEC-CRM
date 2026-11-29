package ui.views;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Dispositivo;
import modelo.Repuesto;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;
import ui.validation.InputValidator;

/**
 * Vista de Almacén de Repuestos (stock, alertas críticas) y Catálogo de Dispositivos.
 */
public class InventarioView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final DefaultTableModel repuestosModel;
    private final DefaultTableModel dispositivosModel;
    private final ModernTable tablaRepuestos;
    private final JLabel lblValorTotal;
    private final JCheckBox chkSoloCriticos;

    public InventarioView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        ModernButton btnReabastecer = new ModernButton("Reabastecer Stock", new VectorIcon(VectorIcon.Type.REFRESH, 16, DesignTokens.COLOR_PRIMARY), ModernButton.Variant.SECONDARY);
        btnReabastecer.addActionListener(e -> abrirDialogoReabastecer());

        ModernButton btnNuevoRepuesto = new ModernButton("Nuevo Repuesto", new VectorIcon(VectorIcon.Type.PLUS, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnNuevoRepuesto.addActionListener(e -> abrirDialogoNuevoRepuesto());

        add(UiHelpers.createPageHeader(
                "Almacén de Repuestos y Equipos",
                "Control de existencias, alertas de stock mínimo e historial de dispositivos",
                btnReabastecer, btnNuevoRepuesto
        ), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(DesignTokens.FONT_BODY_BOLD);
        tabs.setBackground(DesignTokens.COLOR_SURFACE);

        // Pestaña 1: Repuestos
        CardPanel tabRep = new CardPanel();
        tabRep.setLayout(new BorderLayout(0, DesignTokens.SPACE_12));

        JPanel repBar = new JPanel(new BorderLayout());
        repBar.setOpaque(false);
        chkSoloCriticos = new JCheckBox("Mostrar solo repuestos con stock crítico");
        chkSoloCriticos.setFont(DesignTokens.FONT_BODY);
        chkSoloCriticos.setOpaque(false);
        chkSoloCriticos.addActionListener(e -> refresh());

        lblValorTotal = new JLabel("Valor Total Inventario: S/ 0.00");
        lblValorTotal.setFont(DesignTokens.FONT_H3);
        lblValorTotal.setForeground(DesignTokens.COLOR_PRIMARY);

        repBar.add(chkSoloCriticos, BorderLayout.WEST);
        repBar.add(lblValorTotal, BorderLayout.EAST);
        tabRep.add(repBar, BorderLayout.NORTH);

        repuestosModel = new DefaultTableModel(new String[]{"Código", "Descripción del Repuesto", "Precio Unit.", "Stock", "Mínimo", "Valorizado", "Estado"}, 0);
        tablaRepuestos = new ModernTable(repuestosModel);
        tablaRepuestos.getColumnModel().getColumn(6).setCellRenderer(new ModernTable.BadgeCellRenderer(
                txt -> txt.contains("CRÍTICO") ? StatusBadge.Tone.DANGER : StatusBadge.Tone.SUCCESS
        ));
        tablaRepuestos.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaRepuestos.getColumnModel().getColumn(1).setPreferredWidth(240);
        tablaRepuestos.getColumnModel().getColumn(6).setPreferredWidth(130);
        tabRep.add(ModernTable.wrapInScroll(tablaRepuestos), BorderLayout.CENTER);

        // Pestaña 2: Dispositivos
        CardPanel tabDisp = new CardPanel();
        tabDisp.setLayout(new BorderLayout());
        dispositivosModel = new DefaultTableModel(new String[]{"Código", "Tipo", "Marca", "Modelo", "N° Serie", "Ficha / Observaciones"}, 0);
        ModernTable tablaDisp = new ModernTable(dispositivosModel);
        tablaDisp.getColumnModel().getColumn(1).setCellRenderer(new ModernTable.BadgeCellRenderer(
                txt -> "LAPTOP".equalsIgnoreCase(txt) ? StatusBadge.Tone.INFO : StatusBadge.Tone.NEUTRAL
        ));
        tablaDisp.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaDisp.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaDisp.getColumnModel().getColumn(5).setPreferredWidth(300);
        tabDisp.add(ModernTable.wrapInScroll(tablaDisp), BorderLayout.CENTER);

        tabs.addTab("Catálogo de Repuestos", tabRep);
        tabs.addTab("Dispositivos en Taller", tabDisp);
        add(tabs, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        repuestosModel.setRowCount(0);
        var lista = chkSoloCriticos.isSelected() ? servicio.listarRepuestosCriticos() : servicio.getRepuestos();
        for (Repuesto r : lista) {
            repuestosModel.addRow(new Object[]{
                    r.getCodigo(),
                    r.getNombre(),
                    UiHelpers.formatMoney(r.getPrecioUnitario()),
                    r.getStock(),
                    r.getStockMinimo(),
                    UiHelpers.formatMoney(r.getPrecioUnitario() * r.getStock()),
                    r.tieneStockCritico() ? "STOCK CRÍTICO" : "ÓPTIMO"
            });
        }
        lblValorTotal.setText("Valor Total Inventario: " + UiHelpers.formatMoney(servicio.calcularValorTotalInventario()));

        dispositivosModel.setRowCount(0);
        for (Dispositivo d : servicio.getDispositivos()) {
            dispositivosModel.addRow(new Object[]{
                    d.getCodigo(),
                    d.obtenerTipoDispositivo(),
                    d.getMarca(),
                    d.getModelo(),
                    d.getNumeroSerie(),
                    d.getObservaciones()
            });
        }
    }

    private void abrirDialogoNuevoRepuesto() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Registrar Nuevo Repuesto", true);
        dialog.setSize(440, 490);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        FormField ffCod = new FormField("Código SKU", "Ej. REP-005");
        ffCod.setText("REP-" + String.format("%03d", servicio.getRepuestos().size() + 1));
        FormField ffNom = new FormField("Nombre del Repuesto", "Ej. Batería Original Lenovo");
        FormField ffPrecio = new FormField("Precio Unitario (S/)", "Ej. 180.00");
        FormField ffStock = new FormField("Stock Inicial", "Ej. 10");
        FormField ffMin = new FormField("Stock Mínimo de Alerta", "Ej. 3");
        ffMin.setText("3");

        ffCod.setValidator(InputValidator::validarSku);
        ffNom.setValidator(val -> InputValidator.validarTextoTecnico(val, 3, "El nombre del repuesto"));
        ffPrecio.setValidator(val -> InputValidator.validarMontoPositivo(val, "El precio unitario"));
        ffStock.setValidator(val -> InputValidator.validarEnteroPositivo(val, "El stock inicial"));
        ffMin.setValidator(val -> InputValidator.validarEnteroPositivo(val, "El stock mínimo"));

        ffCod.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffNom.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffPrecio.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffStock.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffMin.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(ffCod);
        form.add(ffNom);
        form.add(ffPrecio);
        form.add(ffStock);
        form.add(ffMin);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());

        ModernButton btnSave = new ModernButton("Guardar Repuesto", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnSave.addActionListener(e -> {
            FormField[] campos = {ffCod, ffNom, ffPrecio, ffStock, ffMin};
            FormField primerError = null;
            for (FormField campo : campos) {
                if (!campo.validateField() && primerError == null) {
                    primerError = campo;
                }
            }
            if (primerError != null) {
                primerError.focusInput();
                return;
            }

            double precio = Double.parseDouble(ffPrecio.getText().replace(",", "."));
            int stock = Integer.parseInt(ffStock.getText());
            int min = Integer.parseInt(ffMin.getText());

            Repuesto r = new Repuesto(ffCod.getText().toUpperCase(), ffNom.getText(), precio, stock, min);
            if (!r.validar()) {
                ffNom.setError(r.obtenerMensajeError());
                ffNom.focusInput();
                return;
            }
            if (servicio.registrarRepuesto(r)) {
                refresh();
                dialog.dispose();
                UiHelpers.showInfo(this, "Repuesto Registrado", "Se registró " + r.getNombre() + " correctamente.");
            } else {
                ffCod.setError("Ya existe un repuesto con ese código.");
                ffCod.focusInput();
            }
        });

        footer.add(btnCancel);
        footer.add(btnSave);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void abrirDialogoReabastecer() {
        int row = tablaRepuestos.getSelectedRow();
        String codPre = row >= 0 ? repuestosModel.getValueAt(row, 0).toString() : "";

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Reabastecer Stock", true);
        dialog.setSize(400, 290);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        FormField ffCod = new FormField("Código del Repuesto *", "Ej. REP-003");
        ffCod.setText(codPre);
        ffCod.setValidator(InputValidator::validarSku);
        FormField ffCant = new FormField("Cantidad a Ingresar *", "Entero mayor a 0 (ej. 5)");
        ffCant.setValidator(val -> InputValidator.validarEnteroPositivo(val, "La cantidad"));
        ffCod.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffCant.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(ffCod);
        form.add(ffCant);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());

        ModernButton btnAdd = new ModernButton("Sumar Stock", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnAdd.addActionListener(e -> {
            if (!ffCod.validateField()) { ffCod.focusInput(); return; }
            if (!ffCant.validateField()) { ffCant.focusInput(); return; }
            Repuesto r = servicio.buscarRepuestoPorCodigo(ffCod.getText());
            if (r == null) {
                ffCod.setError("No se encontró el repuesto especificado.");
                ffCod.focusInput();
                return;
            }
            int cant = Integer.parseInt(ffCant.getText());
            if (servicio.reabastecerRepuesto(r.getCodigo(), cant)) {
                refresh();
                dialog.dispose();
                UiHelpers.showInfo(this, "Stock Actualizado", "Nuevo stock de " + r.getNombre() + ": " + r.getStock() + " unidades.");
            }
        });

        footer.add(btnCancel);
        footer.add(btnAdd);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
