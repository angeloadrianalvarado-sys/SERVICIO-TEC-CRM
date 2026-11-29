package ui.views;

import enums.EstadoOrden;
import java.awt.*;
import javax.swing.*;
import modelo.OrdenServicio;
import servicio.ServicioTecnicoCRM;
import ui.components.*;
import ui.theme.DesignTokens;

/**
 * Portal CRM de consulta pública para que el cliente verifique el estado de su equipo.
 */
public class PortalClienteView extends JPanel implements RefreshableView {

    private final ServicioTecnicoCRM servicio;
    private final FormField ffCodigo;
    private final FormField ffDocumento;
    private final CardPanel resultCard;
    private final JLabel lblResOrden;
    private final JLabel lblResTitular;
    private final JLabel lblResEquipo;
    private final JLabel lblResDiagnostico;
    private final JLabel lblResTecnico;
    private final JLabel lblResTotal;
    private final StatusBadge badgeEstado;
    private final JPanel stepsPanel;

    public PortalClienteView(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        setLayout(new BorderLayout(0, DesignTokens.SPACE_20));
        setBackground(DesignTokens.COLOR_BG_APP);
        setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_24));

        add(UiHelpers.createPageHeader(
                "Portal CRM de Consulta para Clientes",
                "Verificación segura del estado de reparación mediante Código de Orden y DNI/RUC",
                new JComponent[0]
        ), BorderLayout.NORTH);

        JPanel centerCol = new JPanel(new BorderLayout(0, DesignTokens.SPACE_20));
        centerCol.setOpaque(false);

        // Tarjeta de búsqueda
        CardPanel searchCard = new CardPanel();
        searchCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, DesignTokens.SPACE_16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.4;

        ffCodigo = new FormField("Código de Orden", "Ej. ORD-0001");
        ffCodigo.setText("ORD-0001");
        ffDocumento = new FormField("DNI o RUC del Titular", "Ej. 72938471");
        ffDocumento.setText("72938471");

        ModernButton btnConsultar = new ModernButton("Consultar Estado", new VectorIcon(VectorIcon.Type.SEARCH, 16, DesignTokens.WHITE), ModernButton.Variant.PRIMARY);
        btnConsultar.addActionListener(e -> consultar());

        gbc.gridx = 0;
        searchCard.add(ffCodigo, gbc);
        gbc.gridx = 1;
        searchCard.add(ffDocumento, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0.2;
        gbc.insets = new Insets(DesignTokens.SPACE_12, 0, 0, 0);
        searchCard.add(btnConsultar, gbc);

        centerCol.add(searchCard, BorderLayout.NORTH);

        // Tarjeta de resultado
        resultCard = new CardPanel();
        resultCard.setLayout(new BorderLayout(0, DesignTokens.SPACE_20));

        JPanel topRes = new JPanel(new BorderLayout());
        topRes.setOpaque(false);
        lblResOrden = new JLabel("Realice una consulta para ver los detalles de su equipo");
        lblResOrden.setFont(DesignTokens.FONT_H2);
        lblResOrden.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        badgeEstado = new StatusBadge("SIN CONSULTA", StatusBadge.Tone.NEUTRAL);
        topRes.add(lblResOrden, BorderLayout.WEST);
        topRes.add(badgeEstado, BorderLayout.EAST);
        resultCard.add(topRes, BorderLayout.NORTH);

        // Barra visual de progreso de etapas
        stepsPanel = new JPanel(new GridLayout(1, 5, DesignTokens.SPACE_8, 0));
        stepsPanel.setOpaque(false);

        JPanel detailsGrid = new JPanel(new GridLayout(5, 1, 0, DesignTokens.SPACE_8));
        detailsGrid.setOpaque(false);
        lblResTitular = createDetailLabel("Titular: -");
        lblResEquipo = createDetailLabel("Dispositivo: -");
        lblResTecnico = createDetailLabel("Técnico Asignado: -");
        lblResDiagnostico = createDetailLabel("Diagnóstico Técnico: -");
        lblResTotal = createDetailLabel("Total Liquidado / Estimado: -");
        lblResTotal.setFont(DesignTokens.FONT_H3);
        lblResTotal.setForeground(DesignTokens.COLOR_PRIMARY);

        detailsGrid.add(lblResTitular);
        detailsGrid.add(lblResEquipo);
        detailsGrid.add(lblResTecnico);
        detailsGrid.add(lblResDiagnostico);
        detailsGrid.add(lblResTotal);

        JPanel midRes = new JPanel(new BorderLayout(0, DesignTokens.SPACE_20));
        midRes.setOpaque(false);
        midRes.add(stepsPanel, BorderLayout.NORTH);
        midRes.add(detailsGrid, BorderLayout.CENTER);
        resultCard.add(midRes, BorderLayout.CENTER);

        centerCol.add(resultCard, BorderLayout.CENTER);
        add(centerCol, BorderLayout.CENTER);

        renderStepper(null);
    }

    private JLabel createDetailLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(DesignTokens.FONT_BODY);
        lbl.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        return lbl;
    }

    private void consultar() {
        ffCodigo.clearError();
        ffDocumento.clearError();

        String cod = ffCodigo.getText().toUpperCase();
        String doc = ffDocumento.getText();
        if (cod.isEmpty()) { ffCodigo.setError("Ingrese el código de orden."); ffCodigo.focusInput(); return; }
        if (doc.isEmpty()) { ffDocumento.setError("Ingrese el DNI o RUC titular."); ffDocumento.focusInput(); return; }

        OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
        if (o == null) {
            ffCodigo.setError("No existe ninguna orden con el código " + cod);
            ffCodigo.focusInput();
            return;
        }
        if (o.getCliente() == null || !o.getCliente().getId().equalsIgnoreCase(doc)) {
            ffDocumento.setError("El documento no coincide con el titular de esta orden.");
            ffDocumento.focusInput();
            return;
        }

        lblResOrden.setText("Orden " + o.getCodigo() + " — " + o.getTipoServicio());
        badgeEstado.setBadge(o.getEstadoActual().getDescripcion(), UiHelpers.toneForEstado(o.getEstadoActual()));
        lblResTitular.setText("Titular: " + o.getCliente().getNombre() + " (" + o.getCliente().getNivel().getEtiqueta() + ")");
        lblResEquipo.setText("Dispositivo: " + (o.getDispositivo() != null ? o.getDispositivo().obtenerFichaTecnica() : "-"));
        lblResTecnico.setText("Técnico a cargo: " + (o.getTecnico() != null ? o.getTecnico().getNombre() : "Por asignar"));
        lblResDiagnostico.setText("Diagnóstico: " + o.getDiagnosticoTecnico());
        lblResTotal.setText("Total Estimado / Liquidado: " + UiHelpers.formatMoney(o.calcularTotal()));
        renderStepper(o.getEstadoActual());
    }

    private void renderStepper(EstadoOrden actual) {
        stepsPanel.removeAll();
        EstadoOrden[] pasos = {
                EstadoOrden.RECIBIDO,
                EstadoOrden.EN_DIAGNOSTICO,
                EstadoOrden.EN_REPARACION,
                EstadoOrden.LISTO_ENTREGA,
                EstadoOrden.ENTREGADO
        };
        int activeIdx = -1;
        if (actual != null) {
            if (actual == EstadoOrden.ESPERA_REPUESTOS) activeIdx = 2;
            for (int i = 0; i < pasos.length; i++) {
                if (pasos[i] == actual) activeIdx = i;
            }
        }
        for (int i = 0; i < pasos.length; i++) {
            boolean reached = actual != null && i <= activeIdx && actual != EstadoOrden.CANCELADO;
            JPanel step = new JPanel(new BorderLayout());
            step.setBackground(reached ? DesignTokens.INFO_BG : DesignTokens.SLATE_100);
            step.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(reached ? DesignTokens.COLOR_PRIMARY : DesignTokens.COLOR_BORDER, 1),
                    DesignTokens.emptyPadding(DesignTokens.SPACE_8)
            ));
            JLabel lbl = new JLabel((i + 1) + ". " + pasos[i].getDescripcion(), SwingConstants.CENTER);
            lbl.setFont(DesignTokens.FONT_SMALL);
            lbl.setForeground(reached ? DesignTokens.COLOR_PRIMARY : DesignTokens.COLOR_TEXT_MUTED);
            step.add(lbl, BorderLayout.CENTER);
            stepsPanel.add(step);
        }
        stepsPanel.revalidate();
        stepsPanel.repaint();
    }

    @Override
    public void refresh() {
        // Si ya hay resultados cargados, re-consultar para mantener sincronizado
        if (!ffCodigo.getText().isEmpty() && !ffDocumento.getText().isEmpty()
                && !lblResOrden.getText().startsWith("Realice una consulta")) {
            consultar();
        }
    }
}
