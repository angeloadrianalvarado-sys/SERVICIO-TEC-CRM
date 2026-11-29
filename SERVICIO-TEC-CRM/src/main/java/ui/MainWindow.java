package ui;

import database.ConexionBD;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import servicio.ServicioTecnicoCRM;
import ui.components.StatusBadge;
import ui.components.VectorIcon;
import ui.theme.DesignTokens;
import ui.views.*;

/**
 * Ventana principal de escritorio para SERVICIO-TEC CRM.
 * Implementa Sidebar fijo de navegación, Topbar de estado y CardLayout sincronizado.
 */
public class MainWindow extends JFrame {

    private final ServicioTecnicoCRM servicio;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, RefreshableView> views = new LinkedHashMap<>();
    private final Map<String, SidebarItem> navItems = new LinkedHashMap<>();
    private final StatusBadge dbBadge;
    private String activeKey = "DASHBOARD";

    public MainWindow(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;

        setTitle("SERVICIO-TEC CRM — Sistema Integral de Servicio Técnico");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1140, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ConexionBD.cerrarConexionReal();
            }
        });

        // 1. Sidebar izquierdo
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(DesignTokens.SIDEBAR_WIDTH, 0));
        sidebar.setBackground(DesignTokens.COLOR_BG_SIDEBAR);

        JPanel brandBox = new JPanel(new BorderLayout(DesignTokens.SPACE_12, 0));
        brandBox.setOpaque(false);
        brandBox.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_20, DesignTokens.SPACE_16, DesignTokens.SPACE_20, DesignTokens.SPACE_16));

        JLabel iconLogo = new JLabel(new VectorIcon(VectorIcon.Type.LAPTOP, 26, DesignTokens.BLUE_500));
        JPanel brandTexts = new JPanel();
        brandTexts.setOpaque(false);
        brandTexts.setLayout(new BoxLayout(brandTexts, BoxLayout.Y_AXIS));
        JLabel lblBrand = new JLabel("SERVICIO-TEC");
        lblBrand.setFont(DesignTokens.FONT_H2);
        lblBrand.setForeground(DesignTokens.COLOR_TEXT_ON_DARK);
        JLabel lblSubBrand = new JLabel("CRM Taller • POO v2.0");
        lblSubBrand.setFont(DesignTokens.FONT_SMALL);
        lblSubBrand.setForeground(DesignTokens.SLATE_400);
        brandTexts.add(lblBrand);
        brandTexts.add(lblSubBrand);
        brandBox.add(iconLogo, BorderLayout.WEST);
        brandBox.add(brandTexts, BorderLayout.CENTER);
        sidebar.add(brandBox, BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_8, DesignTokens.SPACE_12, DesignTokens.SPACE_12, DesignTokens.SPACE_12));

        // Registrar vistas y menú
        registerView("DASHBOARD", "Panel General", VectorIcon.Type.DASHBOARD, new DashboardView(servicio, this::navigateTo), navList);
        registerView("TALLER", "Órdenes y Taller", VectorIcon.Type.CLIPBOARD, new TallerView(servicio), navList);
        registerView("CLIENTES", "Clientes CRM", VectorIcon.Type.USERS, new ClientesView(servicio), navList);
        registerView("TECNICOS", "Técnicos", VectorIcon.Type.WRENCH, new TecnicosView(servicio), navList);
        registerView("INVENTARIO", "Almacén y Equipos", VectorIcon.Type.PACKAGE, new InventarioView(servicio), navList);
        registerView("FACTURACION", "Facturación / Caja", VectorIcon.Type.RECEIPT, new FacturacionView(servicio), navList);
        registerView("PORTAL", "Portal Cliente", VectorIcon.Type.SEARCH, new PortalClienteView(servicio), navList);
        registerView("SQLSERVER", "Base de Datos SQL", VectorIcon.Type.DATABASE, new BaseDatosView(servicio), navList);

        sidebar.add(navList, BorderLayout.CENTER);

        JPanel sidebarFooter = new JPanel(new BorderLayout());
        sidebarFooter.setOpaque(false);
        sidebarFooter.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_12, DesignTokens.SPACE_16, DesignTokens.SPACE_16, DesignTokens.SPACE_16));
        JLabel lblFooter = new JLabel("<html><font color='#94A3B8'>Java 21 + SQL Server<br/>Arquitectura POO Limpia</font></html>");
        lblFooter.setFont(DesignTokens.FONT_SMALL);
        sidebarFooter.add(lblFooter, BorderLayout.CENTER);
        sidebar.add(sidebarFooter, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);

        // 2. Panel derecho: Topbar + Contenido
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(DesignTokens.COLOR_BG_APP);

        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setPreferredSize(new Dimension(0, DesignTokens.TOPBAR_HEIGHT));
        topbar.setBackground(DesignTokens.COLOR_SURFACE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DesignTokens.COLOR_BORDER),
                DesignTokens.emptyPadding(0, DesignTokens.SPACE_24, 0, DesignTokens.SPACE_24)
        ));

        JLabel lblContext = new JLabel("Sistema de Gestión de Servicio Técnico y CRM");
        lblContext.setFont(DesignTokens.FONT_H3);
        lblContext.setForeground(DesignTokens.COLOR_TEXT_SECONDARY);

        boolean bdOk = servicio.isConectadoBaseDatos();
        dbBadge = new StatusBadge(
                bdOk ? "SQL Server Conectado (" + ConexionBD.getUsuario() + ")" : "Modo Memoria (Offline)",
                bdOk ? StatusBadge.Tone.SUCCESS : StatusBadge.Tone.WARNING
        );

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, DesignTokens.SPACE_12, 14));
        topRight.setOpaque(false);
        topRight.add(dbBadge);

        topbar.add(lblContext, BorderLayout.WEST);
        topbar.add(topRight, BorderLayout.EAST);

        rightContainer.add(topbar, BorderLayout.NORTH);
        rightContainer.add(contentPanel, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.CENTER);

        navigateTo("DASHBOARD");
    }

    private void registerView(String key, String label, VectorIcon.Type icon, JPanel panel, JPanel navList) {
        contentPanel.add(panel, key);
        if (panel instanceof RefreshableView rv) {
            views.put(key, rv);
        }
        SidebarItem item = new SidebarItem(key, label, icon);
        navItems.put(key, item);
        navList.add(item);
        navList.add(Box.createVerticalStrut(DesignTokens.SPACE_4));
    }

    public void navigateTo(String key) {
        if (!views.containsKey(key)) return;
        activeKey = key;
        cardLayout.show(contentPanel, key);
        views.get(key).refresh();
        for (SidebarItem item : navItems.values()) {
            item.updateSelection(item.key.equals(activeKey));
        }
        boolean bdOk = servicio.isConectadoBaseDatos();
        dbBadge.setBadge(
                bdOk ? "SQL Server Conectado (" + ConexionBD.getUsuario() + ")" : "Modo Memoria (Offline)",
                bdOk ? StatusBadge.Tone.SUCCESS : StatusBadge.Tone.WARNING
        );
    }

    private class SidebarItem extends JPanel {
        private final String key;
        private final JLabel lblText;
        private boolean selected = false;
        private boolean hovered = false;

        SidebarItem(String key, String text, VectorIcon.Type iconType) {
            this.key = key;
            setLayout(new BorderLayout(DesignTokens.SPACE_12, 0));
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(220, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(true);
            setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_8, DesignTokens.SPACE_12, DesignTokens.SPACE_8, DesignTokens.SPACE_12));

            JLabel lblIcon = new JLabel(new VectorIcon(iconType, 18, DesignTokens.COLOR_TEXT_SIDEBAR));
            lblText = new JLabel(text);
            lblText.setFont(DesignTokens.FONT_BODY_BOLD);
            lblText.setForeground(DesignTokens.COLOR_TEXT_SIDEBAR);

            add(lblIcon, BorderLayout.WEST);
            add(lblText, BorderLayout.CENTER);

            addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(java.awt.event.KeyEvent e) {
                    if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER || e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE) {
                        navigateTo(key);
                    }
                }
            });
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
                @Override
                public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    navigateTo(key);
                }
            });
        }

        void updateSelection(boolean isSelected) {
            this.selected = isSelected;
            lblText.setForeground(isSelected ? DesignTokens.WHITE : DesignTokens.COLOR_TEXT_SIDEBAR);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected || hovered) {
                g2.setColor(selected ? DesignTokens.COLOR_SIDEBAR_ACTIVE : DesignTokens.COLOR_SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), DesignTokens.RADIUS_SM, DesignTokens.RADIUS_SM);
            }
            if (isFocusOwner()) {
                g2.setColor(DesignTokens.BLUE_500);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, DesignTokens.RADIUS_SM, DesignTokens.RADIUS_SM);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
