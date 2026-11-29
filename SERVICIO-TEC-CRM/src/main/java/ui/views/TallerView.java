package ui.views;

import enums.EstadoOrden;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.*;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;
import ui.validation.InputValidator;

/**
 * Vista operativa de Taller: Apertura de órdenes, asignación, diagnóstico, repuestos, cambio de estado e historial.
 */
public class TallerView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final DefaultTableModel tableModel;
    private final ModernTable table;
    private final JCheckBox chkSoloActivas;

    public TallerView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        ModernButton btnNueva = new ModernButton("Aperturar Orden", new VectorIcon(VectorIcon.Type.PLUS, 16, DesignTokens.WHITE), ModernButton.Variant.ACCENT);
        btnNueva.addActionListener(e -> abrirDialogoNuevaOrden());

        add(UiHelpers.createPageHeader(
                "Taller y Órdenes de Servicio",
                "Flujo completo de atención técnica, asignación, repuestos y trazabilidad",
                btnNueva
        ), BorderLayout.NORTH);

        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(0, DesignTokens.SPACE_12));

        // Barra superior de acciones sobre la orden seleccionada
        JPanel toolbar = new JPanel(new BorderLayout(DesignTokens.SPACE_12, 0));
        toolbar.setOpaque(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignTokens.SPACE_8, 0));
        actions.setOpaque(false);

        ModernButton btnTecnico = new ModernButton("Asignar Técnico", ModernButton.Variant.OUTLINE);
        btnTecnico.addActionListener(e -> asignarTecnicoSeleccionado());

        ModernButton btnDiag = new ModernButton("Diagnóstico / M.O.", ModernButton.Variant.OUTLINE);
        btnDiag.addActionListener(e -> registrarDiagnosticoSeleccionado());

        ModernButton btnRepuesto = new ModernButton("+ Repuesto", ModernButton.Variant.OUTLINE);
        btnRepuesto.addActionListener(e -> agregarRepuestoSeleccionado());

        ModernButton btnEstado = new ModernButton("Cambiar Estado", ModernButton.Variant.OUTLINE);
        btnEstado.addActionListener(e -> cambiarEstadoSeleccionado());

        ModernButton btnHoja = new ModernButton("Ver Hoja Técnica", new VectorIcon(VectorIcon.Type.CLIPBOARD, 15, DesignTokens.COLOR_PRIMARY), ModernButton.Variant.SECONDARY);
        btnHoja.addActionListener(e -> verHojaTecnicaSeleccionada());

        actions.add(btnTecnico);
        actions.add(btnDiag);
        actions.add(btnRepuesto);
        actions.add(btnEstado);
        actions.add(btnHoja);

        chkSoloActivas = new JCheckBox("Solo órdenes activas");
        chkSoloActivas.setFont(DesignTokens.FONT_BODY);
        chkSoloActivas.setOpaque(false);
        chkSoloActivas.addActionListener(e -> refresh());

        toolbar.add(actions, BorderLayout.CENTER);
        toolbar.add(chkSoloActivas, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Código", "Fecha", "Servicio", "Cliente", "Equipo", "Técnico", "Estado", "Total Est."}, 0);
        table = new ModernTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new ModernTable.BadgeCellRenderer(UiHelpers::toneForEstado));
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(165);

        card.add(ModernTable.wrapInScroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        List<OrdenServicio> lista = chkSoloActivas.isSelected() ? servicio.listarOrdenesActivas() : servicio.getOrdenes();
        tableModel.setRowCount(0);
        for (OrdenServicio o : lista) {
            tableModel.addRow(new Object[]{
                    o.getCodigo(),
                    o.getFechaIngreso(),
                    o.getTipoServicio(),
                    o.getCliente() != null ? o.getCliente().getNombre() : "-",
                    o.getDispositivo() != null ? o.getDispositivo().getMarca() + " " + o.getDispositivo().getModelo() : "-",
                    o.getTecnico() != null ? o.getTecnico().getNombre() : "Sin asignar",
                    o.getEstadoActual().getDescripcion(),
                    UiHelpers.formatMoney(o.calcularTotal())
            });
        }
    }

    private OrdenServicio getOrdenSeleccionada() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiHelpers.showError(this, "Seleccione una Orden", "Por favor seleccione una orden de la tabla primero.");
            return null;
        }
        String cod = tableModel.getValueAt(row, 0).toString();
        return servicio.buscarOrdenPorCodigo(cod);
    }

    private void abrirDialogoNuevaOrden() {
        if (servicio.getClientes().isEmpty()) {
            UiHelpers.showError(this, "Sin Clientes", "Registre primero un cliente en el módulo de Clientes CRM.");
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Aperturar Nueva Orden de Servicio", true);
        dialog.setSize(520, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        JComboBox<String> cboCliente = new JComboBox<>();
        for (Cliente c : servicio.getClientes()) {
            cboCliente.addItem(c.getId() + " - " + c.getNombre() + " (" + c.getNivel().getEtiqueta() + ")");
        }
        UiHelpers.styleCombo(cboCliente);

        JComboBox<String> cboTipoServ = new JComboBox<>(new String[]{"REPARACION", "MANTENIMIENTO"});
        UiHelpers.styleCombo(cboTipoServ);

        JComboBox<String> cboTipoDisp = new JComboBox<>(new String[]{"Laptop / Portátil", "Smartphone / Celular"});
        UiHelpers.styleCombo(cboTipoDisp);

        FormField ffMarca = new FormField("Marca del Equipo *", "Ej. ASUS, Dell, Lenovo, Apple, Samsung");
        FormField ffModelo = new FormField("Modelo *", "Ej. TUF F15 / Galaxy S23");
        FormField ffSerie = new FormField("Número de Serie *", "Mínimo 4 caracteres reales (ej. SN-882910)");
        FormField ffExtra = new FormField("Accesorios / IMEI *", "Laptop: accesorios dejados | Smartphone: IMEI 15 dígitos");
        FormField ffFalla = new FormField("Falla Reportada por el Cliente *", "Describa detalladamente la falla (mín. 5 caracteres)");

        ffMarca.setValidator(val -> InputValidator.validarTextoTecnico(val, 2, "La marca"));
        ffModelo.setValidator(val -> InputValidator.validarTextoTecnico(val, 2, "El modelo"));
        ffSerie.setValidator(InputValidator::validarSerie);
        ffExtra.setValidator(val -> {
            if (cboTipoDisp.getSelectedIndex() == 1) {
                return InputValidator.validarImei(val);
            }
            return InputValidator.validarTextoTecnico(val, 3, "Los accesorios / estado físico");
        });
        cboTipoDisp.addActionListener(e -> {
            if (!ffExtra.getText().isEmpty()) ffExtra.validateField();
        });
        ffFalla.setValidator(val -> InputValidator.validarTextoTecnico(val, 5, "La falla reportada"));

        addLabeledRow(form, "Cliente Titular", cboCliente);
        addLabeledRow(form, "Tipo de Servicio", cboTipoServ);
        addLabeledRow(form, "Tipo de Dispositivo", cboTipoDisp);
        ffMarca.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffModelo.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffSerie.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffExtra.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffFalla.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(ffMarca);
        form.add(ffModelo);
        form.add(ffSerie);
        form.add(ffExtra);
        form.add(ffFalla);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());

        ModernButton btnSave = new ModernButton("Aperturar Orden", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.ACCENT);
        btnSave.addActionListener(e -> {
            FormField[] campos = {ffMarca, ffModelo, ffSerie, ffExtra, ffFalla};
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

            String selCli = (String) cboCliente.getSelectedItem();
            String docCli = selCli.split(" - ")[0].trim();
            Cliente cliente = servicio.buscarClientePorId(docCli);

            String codDisp = "DISP-" + String.format("%03d", servicio.getDispositivos().size() + 1);
            Dispositivo disp;
            if (cboTipoDisp.getSelectedIndex() == 1) {
                disp = new Smartphone(codDisp, ffMarca.getText(), ffModelo.getText(), ffSerie.getText(), ffFalla.getText(), ffExtra.getText(), 90);
            } else {
                disp = new Laptop(codDisp, ffMarca.getText(), ffModelo.getText(), ffSerie.getText(), ffExtra.getText(), true, false);
            }
            if (!disp.validar()) {
                ffSerie.setError(disp.obtenerMensajeError());
                ffSerie.focusInput();
                return;
            }
            servicio.registrarDispositivo(disp);

            OrdenServicio nueva = servicio.aperturarOrden((String) cboTipoServ.getSelectedItem(), cliente, disp, ffFalla.getText());
            refresh();
            dialog.dispose();
            UiHelpers.showInfo(this, "Orden Aperturada", "Se aperturó la orden " + nueva.getCodigo() + " para " + cliente.getNombre());
        });

        footer.add(btnCancel);
        footer.add(btnSave);

        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void asignarTecnicoSeleccionado() {
        OrdenServicio o = getOrdenSeleccionada();
        if (o == null) return;
        if (servicio.getTecnicos().isEmpty()) {
            UiHelpers.showError(this, "Sin Técnicos", "No hay técnicos registrados.");
            return;
        }

        Tecnico sugerido = servicio.sugerirTecnicoDisponible();
        JComboBox<String> cboTec = new JComboBox<>();
        int idxSug = 0;
        for (int i = 0; i < servicio.getTecnicos().size(); i++) {
            Tecnico t = servicio.getTecnicos().get(i);
            String tag = (sugerido != null && t.getId().equals(sugerido.getId())) ? " [RECOMENDADO]" : "";
            cboTec.addItem(t.getId() + " - " + t.getNombre() + " (" + t.getEspecialidad() + ")" + tag);
            if (!tag.isEmpty()) idxSug = i;
        }
        cboTec.setSelectedIndex(idxSug);
        UiHelpers.styleCombo(cboTec);

        int res = JOptionPane.showConfirmDialog(this, cboTec, "Asignar Técnico a " + o.getCodigo(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION && cboTec.getSelectedItem() != null) {
            String idTec = cboTec.getSelectedItem().toString().split(" - ")[0].trim();
            Tecnico t = servicio.buscarTecnicoPorId(idTec);
            if (t != null) {
                servicio.asignarTecnicoAOrden(o, t, "JEFE_TALLER");
                refresh();
                UiHelpers.showInfo(this, "Técnico Asignado", "Se asignó a " + t.getNombre() + " a la orden " + o.getCodigo());
            }
        }
    }

    private void registrarDiagnosticoSeleccionado() {
        OrdenServicio o = getOrdenSeleccionada();
        if (o == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Diagnóstico y Mano de Obra - " + o.getCodigo(), true);
        dialog.setSize(450, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        FormField ffDiag = new FormField("Diagnóstico Técnico *", "Detalle técnico de la solución (mín. 5 caracteres)");
        if (!"Pendiente de diagnóstico".equalsIgnoreCase(o.getDiagnosticoTecnico())) {
            ffDiag.setText(o.getDiagnosticoTecnico());
        }
        FormField ffMO = new FormField("Costo de Mano de Obra (S/) *", "Monto mayor a 0 (ej. 120.00)");
        if (o.getCostoManoObra() > 0) {
            ffMO.setText(String.valueOf(o.getCostoManoObra()));
        }

        ffDiag.setValidator(val -> InputValidator.validarTextoTecnico(val, 5, "El diagnóstico técnico"));
        ffMO.setValidator(val -> InputValidator.validarMontoPositivo(val, "El costo de mano de obra"));

        ffDiag.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffMO.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(ffDiag);
        form.add(ffMO);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());
        ModernButton btnSave = new ModernButton("Guardar Diagnóstico", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnSave.addActionListener(e -> {
            boolean okDiag = ffDiag.validateField();
            boolean okMo = ffMO.validateField();
            if (!okDiag) { ffDiag.focusInput(); return; }
            if (!okMo) { ffMO.focusInput(); return; }

            double mo = Double.parseDouble(ffMO.getText().replace(",", "."));
            String resp = (o.getTecnico() != null) ? o.getTecnico().getNombre() : "TECNICO";
            o.registrarDiagnostico(ffDiag.getText(), mo, resp);
            servicio.actualizarOrdenEnBD(o);
            refresh();
            dialog.dispose();
            UiHelpers.showInfo(this, "Diagnóstico Guardado", "Subtotal actual de la orden: " + UiHelpers.formatMoney(o.calcularSubtotal()));
        });

        footer.add(btnCancel);
        footer.add(btnSave);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void agregarRepuestoSeleccionado() {
        OrdenServicio o = getOrdenSeleccionada();
        if (o == null) return;
        if (servicio.getRepuestos().isEmpty()) {
            UiHelpers.showError(this, "Sin Repuestos", "No hay repuestos en almacén.");
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Incorporar Repuesto a " + o.getCodigo(), true);
        dialog.setSize(450, 290);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        JComboBox<String> cboRep = new JComboBox<>();
        for (Repuesto r : servicio.getRepuestos()) {
            cboRep.addItem(r.getCodigo() + " - " + r.getNombre() + " (Stock: " + r.getStock() + " | S/ " + r.getPrecioUnitario() + ")");
        }
        UiHelpers.styleCombo(cboRep);
        FormField ffCant = new FormField("Cantidad Requerida *", "Entero mayor a 0");
        ffCant.setText("1");
        ffCant.setValidator(val -> InputValidator.validarEnteroPositivo(val, "La cantidad"));

        addLabeledRow(form, "Seleccionar Repuesto", cboRep);
        ffCant.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(ffCant);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());
        ModernButton btnAdd = new ModernButton("Incorporar", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnAdd.addActionListener(e -> {
            if (!ffCant.validateField()) { ffCant.focusInput(); return; }
            String codRep = cboRep.getSelectedItem().toString().split(" - ")[0].trim();
            Repuesto r = servicio.buscarRepuestoPorCodigo(codRep);
            int cant = Integer.parseInt(ffCant.getText());
            if (r == null || cant > r.getStock()) {
                ffCant.setError("Stock insuficiente (disponible: " + (r != null ? r.getStock() : 0) + ").");
                ffCant.focusInput();
                return;
            }
            if (servicio.incorporarRepuestoAOrden(o, r, cant)) {
                refresh();
                dialog.dispose();
                UiHelpers.showInfo(this, "Repuesto Incorporado", "Se agregó " + r.getNombre() + " a la orden " + o.getCodigo());
            }
        });

        footer.add(btnCancel);
        footer.add(btnAdd);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void cambiarEstadoSeleccionado() {
        OrdenServicio o = getOrdenSeleccionada();
        if (o == null) return;

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Cambiar Estado - " + o.getCodigo(), true);
        dialog.setSize(450, 290);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        JComboBox<EstadoOrden> cboEst = new JComboBox<>(EstadoOrden.values());
        cboEst.setSelectedItem(o.getEstadoActual());
        UiHelpers.styleCombo(cboEst);
        cboEst.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof EstadoOrden est) setText(est.getDescripcion());
                return this;
            }
        });
        FormField ffMotivo = new FormField("Motivo / Observación *", "Ej. Pruebas de estrés superadas");
        ffMotivo.setValidator(val -> InputValidator.validarTextoTecnico(val, 4, "El motivo del cambio"));

        addLabeledRow(form, "Nuevo Estado", cboEst);
        ffMotivo.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(ffMotivo);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());
        ModernButton btnApply = new ModernButton("Actualizar Estado", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnApply.addActionListener(e -> {
            if (!ffMotivo.validateField()) { ffMotivo.focusInput(); return; }
            EstadoOrden nuevo = (EstadoOrden) cboEst.getSelectedItem();
            o.cambiarEstado(nuevo, "OPERADOR", ffMotivo.getText());
            servicio.actualizarOrdenEnBD(o);
            refresh();
            dialog.dispose();
            UiHelpers.showInfo(this, "Estado Actualizado", "Orden " + o.getCodigo() + " ahora está en: " + nuevo.getDescripcion());
        });

        footer.add(btnCancel);
        footer.add(btnApply);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void verHojaTecnicaSeleccionada() {
        OrdenServicio o = getOrdenSeleccionada();
        if (o == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("==============================================================\n");
        sb.append("               HOJA TÉCNICA DE ORDEN DE SERVICIO              \n");
        sb.append("==============================================================\n");
        sb.append(" Código Orden   : ").append(o.getCodigo()).append(" (").append(o.getTipoServicio()).append(")\n");
        sb.append(" Fecha Ingreso  : ").append(o.getFechaIngreso()).append("\n");
        sb.append(" Cliente        : ").append(o.getCliente() != null ? o.getCliente().getNombre() + " [" + o.getCliente().obtenerDocumentoIdentidad() + "]" : "N/A").append("\n");
        sb.append(" Dispositivo    : ").append(o.getDispositivo() != null ? o.getDispositivo().obtenerFichaTecnica() : "N/A").append("\n");
        sb.append(" Falla Reportada: ").append(o.getFallaReportada()).append("\n");
        sb.append(" Diagnóstico    : ").append(o.getDiagnosticoTecnico()).append("\n");
        sb.append(" Técnico Asign. : ").append(o.getTecnico() != null ? o.getTecnico().getNombre() : "Sin asignar").append("\n");
        sb.append(" Estado Actual  : ").append(o.getEstadoActual().getDescripcion()).append("\n");
        sb.append("--------------------------------------------------------------\n");
        sb.append(String.format(" Mano de Obra   : S/ %8.2f%n", o.getCostoManoObra()));
        sb.append(" Repuestos instalados (").append(o.getDetalles().size()).append("):\n");
        for (DetalleServicio d : o.getDetalles()) {
            sb.append("   ").append(d.toString()).append("\n");
        }
        sb.append(String.format(" Sub-Total Base : S/ %8.2f%n", o.calcularSubtotal()));
        sb.append(String.format(" Descuento CRM  : -S/ %7.2f%n", o.obtenerMontoDescuento()));
        sb.append(String.format(" TOTAL ESTIMADO : S/ %8.2f%n", o.calcularTotal()));
        sb.append("--------------------------------------------------------------\n");
        sb.append(" HISTORIAL DE AUDITORÍA:\n");
        for (RegistroHistorial h : o.getHistorial()) {
            sb.append("   ").append(h.toString()).append("\n");
        }
        sb.append("==============================================================");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(DesignTokens.FONT_MONO);
        area.setEditable(false);
        area.setBackground(DesignTokens.SLATE_50);
        area.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_16));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(620, 480));
        JOptionPane.showMessageDialog(this, scroll, "Hoja Técnica - " + o.getCodigo(), JOptionPane.PLAIN_MESSAGE);
    }

    private void addLabeledRow(JPanel container, String label, JComponent field) {
        JPanel row = new JPanel(new BorderLayout(0, DesignTokens.SPACE_4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        row.add(UiHelpers.createFieldLabel(label), BorderLayout.NORTH);
        row.add(field, BorderLayout.CENTER);
        container.add(row);
        container.add(Box.createVerticalStrut(DesignTokens.SPACE_8));
    }
}
