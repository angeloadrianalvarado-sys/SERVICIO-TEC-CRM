package app;

import database.ConexionBD;
import database.PersistenciaLocal;
import enums.EstadoOrden;
import enums.MetodoPago;
import enums.NivelCliente;
import enums.TipoComprobante;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import javax.swing.SwingUtilities;
import modelo.*;
import servicio.ServicioTecnicoCRM;
import ui.MainWindow;
import ui.components.VectorIcon;
import ui.theme.DesignTokens;
import ui.validation.InputValidator;

/**
 * Suite de verificación automatizada para validaciones estrictas, portabilidad, dominio POO e interfaz Swing.
 */
public class VerificacionIntegralTest {

    public static void main(String[] args) throws Exception {
        probarTokensYComponentes();
        probarValidacionesEstrictas();
        probarDominioYRespaldoLocal();
        probarInterfazGrafica();
        System.out.println("VERIFICACION INTEGRAL: TODAS LAS PRUEBAS PASARON EXITOSAMENTE.");
    }

    private static void probarTokensYComponentes() {
        assert DesignTokens.COLOR_PRIMARY != null : "Primary token nulo";
        assert DesignTokens.BUTTON_HEIGHT >= 38 : "Altura de botón accesible inválida";
        assert DesignTokens.FONT_BODY.getSize() >= 13 : "Tamaño fuente base inválido";
        for (VectorIcon.Type t : VectorIcon.Type.values()) {
            VectorIcon icon = new VectorIcon(t, 18, DesignTokens.COLOR_PRIMARY);
            assert icon.getIconWidth() == 18 && icon.getIconHeight() == 18 : "Icono inválido: " + t;
        }
    }

    private static void probarValidacionesEstrictas() {
        // Rechazar ceros, vacíos y basura
        assert InputValidator.validarDni("00000000") != null : "DNI todo ceros debe rechazarse";
        assert InputValidator.validarDni("") != null : "DNI vacío debe rechazarse";
        assert InputValidator.validarDni("72938471") == null : "DNI válido debe pasar";

        assert InputValidator.validarRuc("20000000000") != null : "RUC repetido debe rechazarse";
        assert InputValidator.validarRuc("20601234567") == null : "RUC válido debe pasar";

        assert InputValidator.validarNombre("0", "Nombre") != null : "Nombre '0' debe rechazarse";
        assert InputValidator.validarNombre("12345", "Nombre") != null : "Nombre solo números debe rechazarse";
        assert InputValidator.validarNombre("Carlos Mendoza", "Nombre") == null : "Nombre válido debe pasar";

        assert InputValidator.validarTelefono("000000000") != null : "Teléfono ceros debe rechazarse";
        assert InputValidator.validarTelefono("987654321") == null : "Teléfono válido debe pasar";

        assert InputValidator.validarEmail("sin-arroba") != null : "Email sin @ debe rechazarse";
        assert InputValidator.validarEmail("tony@stark.com") == null : "Email válido debe pasar";

        assert InputValidator.validarSerie("0000") != null : "Serie ceros debe rechazarse";
        assert InputValidator.validarSerie("") != null : "Serie vacía debe rechazarse";
        assert InputValidator.validarSerie("SN-9912") == null : "Serie válida debe pasar";

        assert InputValidator.validarImei("000000000000000") != null : "IMEI ceros debe rechazarse";
        assert InputValidator.validarImei("123") != null : "IMEI corto debe rechazarse";
        assert InputValidator.validarImei("358941092837461") == null : "IMEI válido debe pasar";

        assert InputValidator.validarTextoTecnico("0", 5, "Falla") != null : "Falla '0' debe rechazarse";
        assert InputValidator.validarMontoPositivo("0", "Mano de obra") != null : "Monto 0 debe rechazarse";
        assert InputValidator.validarEnteroPositivo("0", "Cantidad") != null : "Cantidad 0 debe rechazarse";

        // Validar rechazo a nivel de dominio
        Cliente cliInvalido = new Cliente("00000000", "0", "000", "mal", "0", "DNI");
        assert !cliInvalido.validar() : "Cliente con ceros/basura no debe validar";

        Dispositivo dispInvalido = new Laptop("DISP-BAD", "0", "0", "0000", "0", true, false);
        assert !dispInvalido.validar() : "Dispositivo con ceros no debe validar";
    }

    private static void probarDominioYRespaldoLocal() {
        Cliente c = new Cliente("70112233", "Ana Paredes", "999888777", "ana@mail.com", "Av. Lima 100", "DNI");
        assert c.validar() : "Cliente válido debe pasar";
        assert c.getNivel() == NivelCliente.REGULAR : "Nivel inicial debe ser REGULAR";
        c.registrarNuevoServicio();
        c.registrarNuevoServicio();
        assert c.getNivel() == NivelCliente.FRECUENTE : "Con 2 servicios debe subir a FRECUENTE";
        assert c.obtenerPorcentajeDescuento() == 10.0 : "FRECUENTE debe tener 10% descuento";

        Repuesto rep = new Repuesto("REP-TST", "SSD Test", 100.0, 5, 2);
        Dispositivo disp = new Laptop("DISP-TST", "Dell", "XPS 13", "SN-1001", "Cargador", true, false);
        OrdenServicio ord = new OrdenServicio("ORD-TST", "REPARACION", c, disp, "No enciende el equipo");
        assert ord.validar() : "Orden válida debe pasar";
        ord.registrarDiagnostico("Fuente dañada", 50.0, "TECNICO");
        boolean okRep = ord.agregarRepuesto(rep, 1);
        assert okRep : "Debe descontar stock correctamente";
        assert rep.getStock() == 4 : "Stock de repuesto debe reducirse a 4";
        assert Math.abs(ord.calcularSubtotal() - 150.0) < 0.01 : "Subtotal debe ser 150.0";
        assert Math.abs(ord.calcularTotal() - 135.0) < 0.01 : "Total con 10% desc debe ser 135.0";

        Comprobante boleta = new Boleta("B001-99999", ord, MetodoPago.YAPE);
        assert boleta.obtenerTipoComprobante() == TipoComprobante.BOLETA;
        assert boleta.generarDetalleImpreso().contains("B001-99999");

        ord.cambiarEstado(EstadoOrden.ENTREGADO, "CAJA", "Entregado");
        assert ord.estaFinalizada() : "Orden entregada debe estar finalizada";

        // Verificar configuración portable y serialización
        ConexionBD.cargarConfiguracion();
        assert ConexionBD.getBaseDatos() != null && !ConexionBD.getBaseDatos().isEmpty();

        ArrayList<Cliente> clis = new ArrayList<>();
        clis.add(c);
        ArrayList<OrdenServicio> ords = new ArrayList<>();
        ords.add(ord);
        PersistenciaLocal.Snapshot snap = new PersistenciaLocal.Snapshot(
                clis, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), ords, new ArrayList<>()
        );
        assert snap.clientes.size() == 1 && snap.ordenes.size() == 1;
    }

    private static void probarInterfazGrafica() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Entorno headless detectado: omitiendo instanciación de JFrame.");
            return;
        }
        ServicioTecnicoCRM servicio = new ServicioTecnicoCRM();
        SwingUtilities.invokeAndWait(() -> {
            MainWindow win = new MainWindow(servicio);
            String[] keys = {"DASHBOARD", "TALLER", "CLIENTES", "TECNICOS", "INVENTARIO", "FACTURACION", "PORTAL", "SQLSERVER"};
            for (String key : keys) {
                win.navigateTo(key);
            }
            win.dispose();
        });
    }
}
