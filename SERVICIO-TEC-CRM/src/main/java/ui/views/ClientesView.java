package ui.views;

import enums.NivelCliente;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Cliente;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;
import ui.validation.InputValidator;

/**
 * Vista de Gestión de Clientes CRM con búsqueda en vivo, filtro por nivel y formulario validado.
 */
public class ClientesView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final DefaultTableModel tableModel;
    private final JTextField txtBuscar;
    private final JComboBox<String> cboFiltroNivel;
    private final JLabel lblResumen;

    public ClientesView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        ModernButton btnNuevo = new ModernButton("Registrar Cliente", new VectorIcon(VectorIcon.Type.PLUS, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnNuevo.addActionListener(e -> abrirDialogoRegistro());

        add(UiHelpers.createPageHeader(
                "Gestión de Clientes (CRM)",
                "Registro de personas naturales (DNI) y jurídicas (RUC) con niveles de fidelidad",
                btnNuevo
        ), BorderLayout.NORTH);

        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(0, DesignTokens.SPACE_16));

        // Barra de filtros
        JPanel filterBar = new JPanel(new BorderLayout(DesignTokens.SPACE_12, 0));
        filterBar.setOpaque(false);

        JPanel leftFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, DesignTokens.SPACE_12, 0));
        leftFilters.setOpaque(false);

        txtBuscar = new JTextField(22);
        txtBuscar.setFont(DesignTokens.FONT_BODY);
        txtBuscar.setPreferredSize(new Dimension(240, DesignTokens.INPUT_HEIGHT));
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignTokens.COLOR_BORDER_INPUT, 1),
                DesignTokens.emptyPadding(0, DesignTokens.SPACE_12, 0, DesignTokens.SPACE_12)
        ));
        txtBuscar.setToolTipText("Buscar por DNI, RUC o nombre");
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refresh();
            }
        });

        cboFiltroNivel = new JComboBox<>(new String[]{"Todos los niveles", "REGULAR", "FRECUENTE", "VIP"});
        UiHelpers.styleCombo(cboFiltroNivel);
        cboFiltroNivel.setPreferredSize(new Dimension(180, DesignTokens.INPUT_HEIGHT));
        cboFiltroNivel.addActionListener(e -> refresh());

        leftFilters.add(UiHelpers.createFieldLabel("Buscar:"));
        leftFilters.add(txtBuscar);
        leftFilters.add(UiHelpers.createFieldLabel("Nivel CRM:"));
        leftFilters.add(cboFiltroNivel);

        lblResumen = new JLabel("0 clientes");
        lblResumen.setFont(DesignTokens.FONT_SMALL);
        lblResumen.setForeground(DesignTokens.COLOR_TEXT_SECONDARY);

        filterBar.add(leftFilters, BorderLayout.WEST);
        filterBar.add(lblResumen, BorderLayout.EAST);
        card.add(filterBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Documento", "Tipo", "Nombre / Razón Social", "Teléfono", "Email", "Servicios", "Nivel CRM", "Descuento"}, 0);
        ModernTable table = new ModernTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new ModernTable.BadgeCellRenderer(UiHelpers::toneForNivelText));
        table.getColumnModel().getColumn(0).setPreferredWidth(105);
        table.getColumnModel().getColumn(1).setPreferredWidth(55);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);

        card.add(ModernTable.wrapInScroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        String query = txtBuscar.getText().trim().toLowerCase();
        String nivelSel = (String) cboFiltroNivel.getSelectedItem();

        List<Cliente> lista = servicio.getClientes().stream()
                .filter(c -> {
                    if (nivelSel != null && !"Todos los niveles".equals(nivelSel)) {
                        if (!c.getNivel().name().equals(nivelSel)) return false;
                    }
                    if (!query.isEmpty()) {
                        return c.getId().toLowerCase().contains(query) || c.getNombre().toLowerCase().contains(query);
                    }
                    return true;
                })
                .sorted(Comparator.comparing(Cliente::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();

        tableModel.setRowCount(0);
        for (Cliente c : lista) {
            tableModel.addRow(new Object[]{
                    c.getId(),
                    c.getTipoDocumento(),
                    c.getNombre(),
                    c.getTelefono(),
                    c.getEmail(),
                    c.getTotalServicios(),
                    c.getNivel().getEtiqueta(),
                    String.format("%.0f%%", c.obtenerPorcentajeDescuento())
            });
        }
        lblResumen.setText("Mostrando " + lista.size() + " de " + servicio.getClientes().size() + " clientes");
    }

    private void abrirDialogoRegistro() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Registrar Nuevo Cliente", true);
        dialog.setSize(480, 560);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(DesignTokens.COLOR_SURFACE);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        JLabel lblHeader = new JLabel("Datos del Cliente");
        lblHeader.setFont(DesignTokens.FONT_H2);
        lblHeader.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        lblHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tipoRow = new JPanel(new BorderLayout(0, DesignTokens.SPACE_4));
        tipoRow.setOpaque(false);
        tipoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        tipoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        tipoRow.add(UiHelpers.createFieldLabel("Tipo de Documento"), BorderLayout.NORTH);
        JComboBox<String> cboTipo = new JComboBox<>(new String[]{"DNI", "RUC"});
        UiHelpers.styleCombo(cboTipo);
        tipoRow.add(cboTipo, BorderLayout.CENTER);

        FormField ffDoc = new FormField("Número de Documento (DNI 8 / RUC 11 dígitos)", "Ej. 72938471 o 20601234567");
        FormField ffNombre = new FormField("Nombre Completo / Razón Social", "Ej. Carlos Mendoza");
        FormField ffTelefono = new FormField("Teléfono / Celular", "Ej. 987654321");
        FormField ffEmail = new FormField("Correo Electrónico", "Ej. cliente@correo.com");
        FormField ffDireccion = new FormField("Dirección", "Ej. Av. Arequipa 1250");

        ffDoc.setValidator(val -> "RUC".equals(cboTipo.getSelectedItem())
                ? InputValidator.validarRuc(val)
                : InputValidator.validarDni(val));
        cboTipo.addActionListener(e -> {
            if (!ffDoc.getText().isEmpty()) ffDoc.validateField();
        });
        ffNombre.setValidator(val -> InputValidator.validarNombre(val, "El nombre o razón social"));
        ffTelefono.setValidator(InputValidator::validarTelefono);
        ffEmail.setValidator(InputValidator::validarEmail);
        ffDireccion.setValidator(InputValidator::validarDireccion);

        ffDoc.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffTelefono.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffDireccion.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(lblHeader);
        form.add(Box.createVerticalStrut(DesignTokens.SPACE_16));
        form.add(tipoRow);
        form.add(Box.createVerticalStrut(DesignTokens.SPACE_8));
        form.add(ffDoc);
        form.add(ffNombre);
        form.add(ffTelefono);
        form.add(ffEmail);
        form.add(ffDireccion);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancelar = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancelar.addActionListener(e -> dialog.dispose());

        ModernButton btnGuardar = new ModernButton("Guardar Cliente", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnGuardar.addActionListener(e -> {
            FormField[] campos = {ffDoc, ffNombre, ffTelefono, ffEmail, ffDireccion};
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

            String tipo = (String) cboTipo.getSelectedItem();
            Cliente nuevo = new Cliente(ffDoc.getText(), ffNombre.getText(), ffTelefono.getText(), ffEmail.getText(), ffDireccion.getText(), tipo);
            if (!nuevo.validar()) {
                ffDoc.setError(nuevo.obtenerMensajeError());
                ffDoc.focusInput();
                return;
            }
            if (servicio.registrarCliente(nuevo)) {
                refresh();
                dialog.dispose();
                UiHelpers.showInfo(this, "Cliente Registrado", "Cliente " + nuevo.getNombre() + " guardado correctamente.");
            } else {
                ffDoc.setError("Ya existe un cliente registrado con ese documento.");
                ffDoc.focusInput();
            }
        });

        footer.add(btnCancelar);
        footer.add(btnGuardar);

        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
