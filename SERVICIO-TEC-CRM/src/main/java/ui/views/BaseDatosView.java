package ui.views;

import database.ConexionBD;
import java.awt.*;
import javax.swing.*;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;
import ui.validation.InputValidator;

/**
 * Vista de estado de Microsoft SQL Server, configuración portable y ejecución DDL.
 */
public class BaseDatosView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final StatusBadge badgeEstado;
    private final JLabel lblInfo;
    private final JTextArea txtLog;

    public BaseDatosView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_16));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        ModernButton btnConfig = new ModernButton("Configurar Conexión", ModernButton.Variant.OUTLINE);
        btnConfig.addActionListener(e -> abrirDialogoConfiguracion());

        ModernButton btnTest = new ModernButton("Probar Conexión", new VectorIcon(VectorIcon.Type.REFRESH, 16, DesignTokens.COLOR_PRIMARY), ModernButton.Variant.SECONDARY);
        btnTest.addActionListener(e -> probar());

        ModernButton btnDDL = new ModernButton("Instalar / Inicializar BD", new VectorIcon(VectorIcon.Type.DATABASE, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnDDL.addActionListener(e -> inicializar());

        add(UiHelpers.createPageHeader(
                "Conexión Microsoft SQL Server",
                "Diagnóstico JDBC, configuración portable (config/db.properties) y respaldo automático",
                btnConfig, btnTest, btnDDL
        ), BorderLayout.NORTH);

        CardPanel card = new CardPanel();
        card.setLayout(new BorderLayout(0, DesignTokens.SPACE_16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        lblInfo = new JLabel();
        lblInfo.setFont(DesignTokens.FONT_BODY);
        lblInfo.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        badgeEstado = new StatusBadge("VERIFICANDO", StatusBadge.Tone.NEUTRAL);
        top.add(lblInfo, BorderLayout.CENTER);
        top.add(badgeEstado, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setFont(DesignTokens.FONT_MONO);
        txtLog.setEditable(false);
        txtLog.setBackground(DesignTokens.SLATE_50);
        txtLog.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_12));
        JScrollPane scroll = new JScrollPane(txtLog);
        scroll.setBorder(BorderFactory.createLineBorder(DesignTokens.COLOR_BORDER, 1));
        card.add(scroll, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        boolean ok = servicio.isConectadoBaseDatos() && ConexionBD.probarConexion();
        String inst = ConexionBD.getInstancia();
        String destino = (inst != null && !inst.isEmpty())
                ? ConexionBD.getServidor() + "\\" + inst
                : ConexionBD.getServidor() + ":" + ConexionBD.getPuertoActivo();

        badgeEstado.setBadge(ok ? "CONECTADO SQL SERVER" : "MODO PORTABLE LOCAL", ok ? StatusBadge.Tone.SUCCESS : StatusBadge.Tone.WARNING);
        lblInfo.setText(String.format("<html><b>Servidor:</b> %s &nbsp;|&nbsp; <b>Base de Datos:</b> %s &nbsp;|&nbsp; <b>Usuario:</b> %s</html>",
                destino, ConexionBD.getBaseDatos(), ConexionBD.getUsuario()));
        txtLog.setText(
                "Estado actual    : " + (ok ? "Conectado exitosamente mediante Driver JDBC Microsoft SQL Server"
                        : "Operando con respaldo local portable (data/crm_backup.ser)") + "\n" +
                "Base de datos    : " + ConexionBD.getBaseDatos() + "\n" +
                "Destino / Puerto : " + destino + "\n" +
                "Archivo Config   : config/db.properties\n" +
                "Tablas DDL       : Clientes, Tecnicos, Dispositivos, Repuestos, Ordenes, DetallesOrden, HistorialOrden, Comprobantes\n" +
                "Registros activos en sesión:\n" +
                "  - Clientes     : " + servicio.getClientes().size() + "\n" +
                "  - Técnicos     : " + servicio.getTecnicos().size() + "\n" +
                "  - Dispositivos : " + servicio.getDispositivos().size() + "\n" +
                "  - Repuestos    : " + servicio.getRepuestos().size() + "\n" +
                "  - Órdenes      : " + servicio.getOrdenes().size() + "\n" +
                "  - Comprobantes : " + servicio.getComprobantes().size()
        );
    }

    private void abrirDialogoConfiguracion() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Configurar SQL Server Portable", true);
        dialog.setSize(460, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setBackground(DesignTokens.COLOR_SURFACE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        FormField ffHost = new FormField("Servidor / Host *", "Ej. 127.0.0.1 o localhost");
        ffHost.setText(ConexionBD.getServidor());
        ffHost.setValidator(val -> InputValidator.esVacio(val) ? "El servidor es obligatorio." : null);

        FormField ffPuerto = new FormField("Puerto TCP (ej. 1434 o 1433)", "Puerto TCP de SQL Server");
        ffPuerto.setText(String.valueOf(ConexionBD.getPuertoActivo()));
        ffPuerto.setValidator(val -> InputValidator.validarEnteroPositivo(val, "El puerto"));

        FormField ffInstancia = new FormField("Instancia (opcional, ej. SQLEXPRESS)", "Dejar vacío para instancia predeterminada");
        ffInstancia.setText(ConexionBD.getInstancia());

        FormField ffBD = new FormField("Base de Datos *", "ServicioTecCRM_DB");
        ffBD.setText(ConexionBD.getBaseDatos());
        ffBD.setValidator(val -> InputValidator.validarTextoTecnico(val, 3, "El nombre de la base de datos"));

        FormField ffUser = new FormField("Usuario SQL *", "Ej. sa");
        ffUser.setText(ConexionBD.getUsuario());
        ffUser.setValidator(val -> InputValidator.esVacio(val) ? "El usuario es obligatorio." : null);

        FormField ffPass = new FormField("Contraseña SQL", "Contraseña del usuario SQL");
        ffPass.setText("sqldev");

        for (FormField ff : new FormField[]{ffHost, ffPuerto, ffInstancia, ffBD, ffUser, ffPass}) {
            ff.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(ff);
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, DesignTokens.SPACE_12));
        footer.setBackground(DesignTokens.COLOR_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, DesignTokens.COLOR_BORDER));

        ModernButton btnCancel = new ModernButton("Cancelar", ModernButton.Variant.OUTLINE);
        btnCancel.addActionListener(e -> dialog.dispose());

        ModernButton btnSave = new ModernButton("Guardar y Conectar", new VectorIcon(VectorIcon.Type.CHECK, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnSave.addActionListener(e -> {
            if (!ffHost.validateField()) { ffHost.focusInput(); return; }
            if (!ffPuerto.validateField()) { ffPuerto.focusInput(); return; }
            if (!ffBD.validateField()) { ffBD.focusInput(); return; }
            if (!ffUser.validateField()) { ffUser.focusInput(); return; }

            int p = Integer.parseInt(ffPuerto.getText());
            ConexionBD.guardarConfiguracion(ffHost.getText(), p, ffInstancia.getText(), ffBD.getText(), ffUser.getText(), ffPass.getText());
            boolean ok = servicio.reconectarYInicializarBD();
            refresh();
            dialog.dispose();
            if (ok) {
                UiHelpers.showInfo(this, "Conectado", "Configuración guardada y conectada a SQL Server exitosamente.");
            } else {
                UiHelpers.showError(this, "Aviso de Conexión", "Configuración guardada, pero SQL Server no respondió. Se mantiene respaldo local portable.");
            }
        });

        footer.add(btnCancel);
        footer.add(btnSave);
        dialog.add(new JScrollPane(form), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void probar() {
        boolean ok = ConexionBD.probarConexion();
        refresh();
        if (ok) {
            UiHelpers.showInfo(this, "Conexión Exitosa", "Conexión verificada correctamente con SQL Server (" + ConexionBD.getBaseDatos() + ").");
        } else {
            UiHelpers.showError(this, "Modo Portable Activo", "SQL Server no respondió en esta máquina. Sus datos se guardan automáticamente en data/crm_backup.ser.");
        }
    }

    private void inicializar() {
        boolean ok = servicio.reconectarYInicializarBD();
        refresh();
        if (ok) {
            UiHelpers.showInfo(this, "BD Instalada", "Base de datos y 8 tablas inicializadas y sincronizadas en SQL Server.");
        } else {
            UiHelpers.showError(this, "Sin Motor SQL Server", "No se detectó SQL Server activo. Sus datos siguen respaldados localmente en data/crm_backup.ser.");
        }
    }
}
