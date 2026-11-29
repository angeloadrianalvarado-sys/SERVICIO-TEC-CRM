package ui.views;

import java.awt.*;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.OrdenServicio;
import modelo.Repuesto;
import modelo.Tecnico;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;

/**
 * Vista principal (Dashboard) con KPIs en vivo, órdenes activas y alertas de taller.
 */
public class DashboardView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final Consumer<String> navigator;

    private final KpiCard kpiOrdenes;
    private final KpiCard kpiFacturacion;
    private final KpiCard kpiStockCritico;
    private final KpiCard kpiClientes;

    private final DefaultTableModel ordenesModel;
    private final DefaultTableModel alertasModel;
    private final JLabel lblTecnicoSugerido;
    private final JLabel lblPromedioMO;

    public DashboardView(ServicioTecnicoCRM servicio, Consumer<String> navigator) {
        this.servicio = servicio;
        this.navigator = navigator;

        setLayout(new BorderLayout(0, DesignTokens.SPACE_20));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        ModernButton btnNuevaOrden = new ModernButton("Nueva Orden", new VectorIcon(VectorIcon.Type.PLUS, 16, DesignTokens.WHITE), ModernButton.Variant.ACCENT);
        btnNuevaOrden.addActionListener(e -> navigator.accept("TALLER"));

        ModernButton btnPortal = new ModernButton("Portal Cliente", new VectorIcon(VectorIcon.Type.SEARCH, 16, DesignTokens.COLOR_PRIMARY), ModernButton.Variant.SECONDARY);
        btnPortal.addActionListener(e -> navigator.accept("PORTAL"));

        ModernButton btnRefrescar = new ModernButton("Actualizar", new VectorIcon(VectorIcon.Type.REFRESH, 16, DesignTokens.COLOR_TEXT_PRIMARY), ModernButton.Variant.OUTLINE);
        btnRefrescar.addActionListener(e -> refresh());

        add(UiHelpers.createPageHeader(
                "Panel General del Taller",
                "Resumen operativo en tiempo real, carga de técnicos y facturación",
                btnRefrescar, btnPortal, btnNuevaOrden
        ), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, DesignTokens.SPACE_20));
        body.setOpaque(false);

        // Grid 4 KPIs
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, DesignTokens.SPACE_16, 0));
        kpiGrid.setOpaque(false);

        kpiOrdenes = new KpiCard("Órdenes Activas", "0", "En proceso de taller", VectorIcon.Type.CLIPBOARD, DesignTokens.INFO_BG, DesignTokens.INFO_FG);
        kpiFacturacion = new KpiCard("Facturación Total", "S/ 0.00", "Comprobantes emitidos", VectorIcon.Type.CHART, DesignTokens.SUCCESS_BG, DesignTokens.SUCCESS_FG);
        kpiStockCritico = new KpiCard("Stock Crítico", "0", "Repuestos por reabastecer", VectorIcon.Type.ALERT, DesignTokens.WARNING_BG, DesignTokens.WARNING_FG);
        kpiClientes = new KpiCard("Clientes CRM", "0", "Cartera activa", VectorIcon.Type.USERS, DesignTokens.BLUE_100, DesignTokens.COLOR_PRIMARY);

        kpiGrid.add(kpiOrdenes);
        kpiGrid.add(kpiFacturacion);
        kpiGrid.add(kpiStockCritico);
        kpiGrid.add(kpiClientes);
        body.add(kpiGrid, BorderLayout.NORTH);

        // Contenido inferior dividido: Izquierda (Órdenes en taller) | Derecha (Alertas + Técnico óptimo)
        JPanel splitPanel = new JPanel(new GridBagLayout());
        splitPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Tarjeta izquierda: Órdenes recientes
        CardPanel cardOrdenes = new CardPanel();
        cardOrdenes.setLayout(new BorderLayout());
        ModernButton btnVerTaller = new ModernButton("Ir al Taller", ModernButton.Variant.OUTLINE);
        btnVerTaller.addActionListener(e -> navigator.accept("TALLER"));
        cardOrdenes.add(UiHelpers.createSectionHeader("Órdenes Activas en Taller", btnVerTaller), BorderLayout.NORTH);

        ordenesModel = new DefaultTableModel(new String[]{"Código", "Cliente", "Equipo", "Técnico", "Estado", "Total Est."}, 0);
        ModernTable tablaOrdenes = new ModernTable(ordenesModel);
        tablaOrdenes.getColumnModel().getColumn(4).setCellRenderer(new ModernTable.BadgeCellRenderer(UiHelpers::toneForEstado));
        tablaOrdenes.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaOrdenes.getColumnModel().getColumn(4).setPreferredWidth(160);
        cardOrdenes.add(ModernTable.wrapInScroll(tablaOrdenes), BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, 0, 0, DesignTokens.SPACE_16);
        splitPanel.add(cardOrdenes, gbc);

        // Columna derecha: Sugerencia + Alertas
        JPanel rightCol = new JPanel(new BorderLayout(0, DesignTokens.SPACE_16));
        rightCol.setOpaque(false);

        CardPanel cardSugerencia = new CardPanel();
        cardSugerencia.setLayout(new BorderLayout(0, DesignTokens.SPACE_8));
        cardSugerencia.add(UiHelpers.createSectionHeader("Balanceo de Carga (Streams)", null), BorderLayout.NORTH);

        JPanel infoCol = new JPanel();
        infoCol.setOpaque(false);
        infoCol.setLayout(new BoxLayout(infoCol, BoxLayout.Y_AXIS));
        lblTecnicoSugerido = new JLabel("Calculando técnico disponible...");
        lblTecnicoSugerido.setFont(DesignTokens.FONT_BODY_BOLD);
        lblTecnicoSugerido.setForeground(DesignTokens.COLOR_PRIMARY);
        lblPromedioMO = new JLabel("Promedio Mano de Obra: S/ 0.00");
        lblPromedioMO.setFont(DesignTokens.FONT_SMALL);
        lblPromedioMO.setForeground(DesignTokens.COLOR_TEXT_SECONDARY);
        infoCol.add(lblTecnicoSugerido);
        infoCol.add(Box.createVerticalStrut(DesignTokens.SPACE_8));
        infoCol.add(lblPromedioMO);
        cardSugerencia.add(infoCol, BorderLayout.CENTER);
        rightCol.add(cardSugerencia, BorderLayout.NORTH);

        CardPanel cardAlertas = new CardPanel();
        cardAlertas.setLayout(new BorderLayout());
        ModernButton btnVerInv = new ModernButton("Inventario", ModernButton.Variant.OUTLINE);
        btnVerInv.addActionListener(e -> navigator.accept("INVENTARIO"));
        cardAlertas.add(UiHelpers.createSectionHeader("Alertas de Stock Crítico", btnVerInv), BorderLayout.NORTH);

        alertasModel = new DefaultTableModel(new String[]{"Repuesto", "Stock", "Estado"}, 0);
        ModernTable tablaAlertas = new ModernTable(alertasModel);
        tablaAlertas.getColumnModel().getColumn(2).setCellRenderer(new ModernTable.BadgeCellRenderer(
                txt -> txt.contains("CRÍTICO") ? StatusBadge.Tone.DANGER : StatusBadge.Tone.SUCCESS
        ));
        tablaAlertas.getColumnModel().getColumn(1).setPreferredWidth(60);
        tablaAlertas.getColumnModel().getColumn(2).setPreferredWidth(100);
        cardAlertas.add(ModernTable.wrapInScroll(tablaAlertas), BorderLayout.CENTER);
        rightCol.add(cardAlertas, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 0, 0);
        splitPanel.add(rightCol, gbc);

        body.add(splitPanel, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        ArrayList<OrdenServicio> activas = servicio.listarOrdenesActivas();
        ArrayList<Repuesto> criticos = servicio.listarRepuestosCriticos();

        kpiOrdenes.setMetric(
                String.valueOf(activas.size()),
                "Total histórico: " + servicio.getOrdenes().size() + " órdenes"
        );
        kpiFacturacion.setMetric(
                UiHelpers.formatMoney(servicio.calcularFacturacionTotal()),
                servicio.getComprobantes().size() + " comprobantes emitidos"
        );
        kpiStockCritico.setMetric(
                String.valueOf(criticos.size()),
                "Valor almacén: " + UiHelpers.formatMoney(servicio.calcularValorTotalInventario())
        );
        kpiClientes.setMetric(
                String.valueOf(servicio.getClientes().size()),
                servicio.getTecnicos().size() + " técnicos registrados"
        );

        ordenesModel.setRowCount(0);
        for (OrdenServicio o : activas) {
            ordenesModel.addRow(new Object[]{
                    o.getCodigo(),
                    o.getCliente() != null ? o.getCliente().getNombre() : "-",
                    o.getDispositivo() != null ? o.getDispositivo().getMarca() + " " + o.getDispositivo().getModelo() : "-",
                    o.getTecnico() != null ? o.getTecnico().getNombre() : "Sin asignar",
                    o.getEstadoActual().getDescripcion(),
                    UiHelpers.formatMoney(o.calcularTotal())
            });
        }

        alertasModel.setRowCount(0);
        if (criticos.isEmpty()) {
            alertasModel.addRow(new Object[]{"Todos los repuestos abastecidos", "-", "OK"});
        } else {
            for (Repuesto r : criticos) {
                alertasModel.addRow(new Object[]{
                        r.getNombre(),
                        r.getStock() + " / " + r.getStockMinimo(),
                        "CRÍTICO"
                });
            }
        }

        Tecnico sugerido = servicio.sugerirTecnicoDisponible();
        if (sugerido != null) {
            lblTecnicoSugerido.setText("<html>Sugerido: <b>" + sugerido.getNombre() + "</b> (" + sugerido.getEspecialidad() + ", " + sugerido.getOrdenesAtendidas() + " órd.)</html>");
        } else {
            lblTecnicoSugerido.setText("No hay técnicos disponibles en este momento.");
        }
        lblPromedioMO.setText("Promedio Mano de Obra: " + UiHelpers.formatMoney(servicio.calcularPromedioManoObra())
                + "  |  Dispositivos: " + servicio.getDispositivos().size());
    }
}
