package ui.views;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Tecnico;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;
import ui.validation.InputValidator;

/**
 * Vista de Técnicos con disponibilidad, carga laboral y sugerencia algorítmica (Streams).
 */
public class TecnicosView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final DefaultTableModel tableModel;
    private final JLabel lblBannerSugerido;

    public TecnicosView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        ModernButton btnSugerir = new ModernButton("Sugerir Óptimo (Streams)", new VectorIcon(VectorIcon.Type.WRENCH, 16, DesignTokens.COLOR_PRIMARY), ModernButton.Variant.SECONDARY);
        btnSugerir.addActionListener(e -> mostrarSugerido());

        ModernButton btnNuevo = new ModernButton("Registrar Técnico", new VectorIcon(VectorIcon.Type.PLUS, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnNuevo.addActionListener(e -> abrirDialogoRegistro());

        add(UiHelpers.createPageHeader(
                "Gestión de Técnicos Especialistas",
                "Control de carga laboral, disponibilidad y balanceo automático",
                btnSugerir, btnNuevo
        ), BorderLayout.NORTH);

        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(0, DesignTokens.SPACE_12));

        lblBannerSugerido = new JLabel(" ");
        lblBannerSugerido.setFont(DesignTokens.FONT_BODY_BOLD);
        lblBannerSugerido.setForeground(DesignTokens.INFO_FG);
        lblBannerSugerido.setOpaque(true);
        lblBannerSugerido.setBackground(DesignTokens.INFO_BG);
        lblBannerSugerido.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DesignTokens.INFO_BORDER, 1),
                DesignTokens.emptyPadding(DesignTokens.SPACE_8, DesignTokens.SPACE_12, DesignTokens.SPACE_8, DesignTokens.SPACE_12)
        ));
        card.add(lblBannerSugerido, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"DNI", "Nombre Completo", "Especialidad", "Teléfono", "Email", "Órdenes Atendidas", "Estado"}, 0);
        ModernTable table = new ModernTable(tableModel);
        table.getColumnModel().getColumn(6).setCellRenderer(new ModernTable.BadgeCellRenderer(
                txt -> "DISPONIBLE".equals(txt) ? StatusBadge.Tone.SUCCESS : StatusBadge.Tone.WARNING
        ));
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(115);

        card.add(ModernTable.wrapInScroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (Tecnico t : servicio.getTecnicos()) {
            tableModel.addRow(new Object[]{
                    t.getId(),
                    t.getNombre(),
                    t.getEspecialidad(),
                    t.getTelefono(),
                    t.getEmail(),
                    t.getOrdenesAtendidas(),
                    t.isDisponible() ? "DISPONIBLE" : "OCUPADO"
            });
        }
        Tecnico sug = servicio.sugerirTecnicoDisponible();
        if (sug != null) {
            lblBannerSugerido.setText("Técnico recomendado por balanceo de carga (Streams): " + sug.getNombre() + " — Especialidad: " + sug.getEspecialidad() + " (" + sug.getOrdenesAtendidas() + " órdenes)");
        } else {
            lblBannerSugerido.setText("Actualmente todos los técnicos están ocupados en reparaciones activas.");
        }
    }

    private void mostrarSugerido() {
        Tecnico sug = servicio.sugerirTecnicoDisponible();
        if (sug != null) {
            UiHelpers.showInfo(this, "Sugerencia Algorítmica (Streams)",
                    "Técnico óptimo disponible:\n\n" +
                    "Nombre: " + sug.getNombre() + "\n" +
                    "DNI: " + sug.getId() + "\n" +
                    "Especialidad: " + sug.getEspecialidad() + "\n" +
                    "Órdenes atendidas: " + sug.getOrdenesAtendidas());
        } else {
            UiHelpers.showError(this, "Sin Técnicos Disponibles", "No hay técnicos disponibles en este momento.");
        }
    }

    private void abrirDialogoRegistro() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Registrar Nuevo Técnico", true);
        dialog.setSize(450, 490);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        FormField ffDni = new FormField("DNI (8 dígitos)", "Ej. 45678901");
        FormField ffNombre = new FormField("Nombre Completo", "Ej. Adrián Alvarado");
        FormField ffTel = new FormField("Teléfono", "Ej. 994567812");
        FormField ffEmail = new FormField("Email Corporativo", "Ej. tecnico@taller.com");
        FormField ffEsp = new FormField("Especialidad Técnica", "Ej. Laptops, Microelectrónica, Smartphones");

        ffDni.setValidator(InputValidator::validarDni);
        ffNombre.setValidator(val -> InputValidator.validarNombre(val, "El nombre"));
        ffTel.setValidator(InputValidator::validarTelefono);
        ffEmail.setValidator(InputValidator::validarEmail);
        ffEsp.setValidator(val -> InputValidator.validarTextoTecnico(val, 3, "La especialidad"));

        ffDni.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffTel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        ffEsp.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(ffDni);
        form.add(ffNombre);
        form.add(ffTel);
        form.add(ffEmail);
        form.add(ffEsp);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancelar = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancelar.addActionListener(e -> dialog.dispose());

        ModernButton btnGuardar = new ModernButton("Guardar Técnico", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnGuardar.addActionListener(e -> {
            FormField[] campos = {ffDni, ffNombre, ffTel, ffEmail, ffEsp};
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
            Tecnico t = new Tecnico(ffDni.getText(), ffNombre.getText(), ffTel.getText(), ffEmail.getText(), ffEsp.getText());
            if (!t.validar()) {
                ffDni.setError(t.obtenerMensajeError());
                ffDni.focusInput();
                return;
            }
            if (servicio.buscarTecnicoPorId(t.getId()) != null) {
                ffDni.setError("Ya existe un técnico registrado con ese DNI.");
                ffDni.focusInput();
                return;
            }
            if (servicio.registrarTecnico(t)) {
                refresh();
                dialog.dispose();
                UiHelpers.showInfo(this, "Técnico Registrado", "Se registró al técnico " + t.getNombre());
            }
        });

        footer.add(btnCancelar);
        footer.add(btnGuardar);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
