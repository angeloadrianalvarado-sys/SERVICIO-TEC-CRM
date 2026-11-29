package app;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import servicio.ServicioTecnicoCRM;
import ui.MainWindow;

public class Main {
    public static void main(String[] args) {
        System.out.println("  ==========================================================================");
        System.out.println("                 INICIANDO SERVICIO-TEC CRM (POO + SQL SERVER)              ");
        System.out.println("  ==========================================================================");

        ServicioTecnicoCRM servicio = new ServicioTecnicoCRM();

        boolean forceConsole = false;
        if (args != null) {
            for (String arg : args) {
                if ("--consola".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                    forceConsole = true;
                    break;
                }
            }
        }

        if (forceConsole || GraphicsEnvironment.isHeadless()) {
            MenuConsola menu = new MenuConsola(servicio);
            menu.iniciar();
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            MainWindow window = new MainWindow(servicio);
            window.setVisible(true);
        });
    }
}
