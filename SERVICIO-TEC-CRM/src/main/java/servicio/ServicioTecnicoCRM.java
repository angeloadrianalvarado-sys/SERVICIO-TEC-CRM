package servicio;

import database.*;
import enums.*;
import interfaces.INotificable;
import modelo.*;
import java.util.*;
import java.util.stream.Collectors;

public class ServicioTecnicoCRM implements INotificable {
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final TecnicoDAO tecnicoDAO = new TecnicoDAO();
    private final DispositivoDAO dispositivoDAO = new DispositivoDAO();
    private final RepuestoDAO repuestoDAO = new RepuestoDAO();
    private final OrdenServicioDAO ordenDAO = new OrdenServicioDAO();
    private final ComprobanteDAO comprobanteDAO = new ComprobanteDAO();

    // Colecciones dinámicas en memoria (ArrayList y HashMap)
    private final ArrayList<Cliente> clientes = new ArrayList<>();
    private final ArrayList<Tecnico> tecnicos = new ArrayList<>();
    private final ArrayList<Dispositivo> dispositivos = new ArrayList<>();
    private final ArrayList<Repuesto> repuestos = new ArrayList<>();
    private final ArrayList<OrdenServicio> ordenes = new ArrayList<>();
    private final ArrayList<Comprobante> comprobantes = new ArrayList<>();

    private final Map<String, Cliente> mapaClientes = new HashMap<>();
    private final Map<String, OrdenServicio> mapaOrdenes = new HashMap<>();
    private final Map<String, Repuesto> mapaRepuestos = new HashMap<>();

    private boolean conectadoBaseDatos = false;
    private int correlativoOrden = 1;
    private int correlativoComprobante = 1;

    public ServicioTecnicoCRM() {
        iniciarServicio();
    }

    private void iniciarServicio() {
        // Intentar conectar e inicializar tablas en Microsoft SQL Server
        conectadoBaseDatos = DatabaseInitializer.inicializarBaseDeDatos();

        if (conectadoBaseDatos) {
            System.out.println("  [BD SQL SERVER] Conectado exitosamente como usuario: " + ConexionBD.getUsuario());
            System.out.println("  [BD SQL SERVER] Base de datos verificada: " + ConexionBD.getBaseDatos());
            cargarDesdeBaseDeDatos();
            if (clientes.isEmpty() && PersistenciaLocal.existeRespaldo()) {
                cargarDesdeRespaldoLocal();
                sincronizarMemoriaHaciaBD();
            }
        } else {
            System.out.println("  [AVISO] SQL Server no disponible. Activando respaldo local portable (data/crm_backup.ser).");
            cargarDesdeRespaldoLocal();
        }

        // Si no hay datos registrados ni en BD ni en respaldo local, sembrar datos de prueba
        if (clientes.isEmpty()) {
            cargarDatosSemilla();
        }

        guardarRespaldoLocal();
        actualizarCorrelativos();
    }

    private void cargarDesdeRespaldoLocal() {
        PersistenciaLocal.Snapshot snap = PersistenciaLocal.cargar();
        if (snap == null) return;
        clientes.clear(); clientes.addAll(snap.clientes);
        tecnicos.clear(); tecnicos.addAll(snap.tecnicos);
        dispositivos.clear(); dispositivos.addAll(snap.dispositivos);
        repuestos.clear(); repuestos.addAll(snap.repuestos);
        ordenes.clear(); ordenes.addAll(snap.ordenes);
        comprobantes.clear(); comprobantes.addAll(snap.comprobantes);

        mapaClientes.clear();
        mapaOrdenes.clear();
        mapaRepuestos.clear();
        clientes.forEach(c -> mapaClientes.put(c.getId(), c));
        ordenes.forEach(o -> mapaOrdenes.put(o.getCodigo(), o));
        repuestos.forEach(r -> mapaRepuestos.put(r.getCodigo(), r));
    }

    private void guardarRespaldoLocal() {
        PersistenciaLocal.guardar(new PersistenciaLocal.Snapshot(
                clientes, tecnicos, dispositivos, repuestos, ordenes, comprobantes
        ));
    }

    private void sincronizarMemoriaHaciaBD() {
        if (!conectadoBaseDatos) return;
        clientes.forEach(clienteDAO::insertar);
        tecnicos.forEach(tecnicoDAO::insertar);
        dispositivos.forEach(dispositivoDAO::insertar);
        repuestos.forEach(repuestoDAO::insertar);
        ordenes.forEach(ordenDAO::insertar);
        comprobantes.forEach(comprobanteDAO::insertar);
    }

    private void cargarDesdeBaseDeDatos() {
        clientes.addAll(clienteDAO.listarTodos());
        
        tecnicos.addAll(tecnicoDAO.listarTodos());
        dispositivos.addAll(dispositivoDAO.listarTodos());
        repuestos.addAll(repuestoDAO.listarTodos());
        ordenes.addAll(ordenDAO.listarTodos());
        comprobantes.addAll(comprobanteDAO.listarTodos());

        // Indexar en mapas
        clientes.forEach(c -> mapaClientes.put(c.getId(), c));
        ordenes.forEach(o -> mapaOrdenes.put(o.getCodigo(), o));
        repuestos.forEach(r -> mapaRepuestos.put(r.getCodigo(), r));
    }

    private void cargarDatosSemilla() {
        Cliente c1 = new Cliente("72938471", "Jorge Ramírez", "981234567", "jorge@gmail.com", "Av. Brasil 1234, Lima", "DNI");
        c1.registrarNuevoServicio(); // 1 servicio -> REGULAR
        Cliente c2 = new Cliente("41235678", "María Torres", "976543210", "maria.t@hotmail.com", "Jr. Huancayo 450, Lima", "DNI");
        c2.registrarNuevoServicio();
        c2.registrarNuevoServicio(); // 2 servicios -> FRECUENTE (10% desc)
        Cliente c3 = new Cliente("20601234567", "Tech Solutions S.A.C.", "998877665", "contacto@techsol.pe", "Av. Javier Prado 2050", "RUC");
        c3.registrarNuevoServicio();
        c3.registrarNuevoServicio();
        c3.registrarNuevoServicio();
        c3.registrarNuevoServicio(); // 4 servicios -> VIP (20% desc)

        registrarCliente(c1);
        registrarCliente(c2);
        registrarCliente(c3);

        Tecnico t1 = new Tecnico("45678901", "Adrián Alvarado", "994567812", "azalva@taller.com", "Laptops y Placas Madre");
        Tecnico t2 = new Tecnico("48901234", "Luis Quispe", "987123456", "lquispe@taller.com", "Smartphones y Tablets");
        registrarTecnico(t1);
        registrarTecnico(t2);

        Dispositivo d1 = new Laptop("DISP-001", "ASUS", "TUF Gaming F15", "SN-ASUS-9912", "No da video tras corte eléctrico", true, true);
        Dispositivo d2 = new Smartphone("DISP-002", "Samsung", "Galaxy S23", "SN-SM-8844", "Pantalla táctil quebrada", "358941092837461", 85);
        registrarDispositivo(d1);
        registrarDispositivo(d2);

        Repuesto r1 = new Repuesto("REP-001", "Pasta Térmica Artic MX-4", 35.00, 15, 5);
        Repuesto r2 = new Repuesto("REP-002", "SSD NVMe 1TB Kingston NV2", 240.00, 8, 3);
        Repuesto r3 = new Repuesto("REP-003", "Memoria RAM DDR4 16GB 3200MHz", 160.00, 2, 4); // Stock crítico
        Repuesto r4 = new Repuesto("REP-004", "Display Pantalla OLED 6.1 Samsung", 380.00, 1, 3); // Stock crítico
        registrarRepuesto(r1);
        registrarRepuesto(r2);
        registrarRepuesto(r3);
        registrarRepuesto(r4);

        OrdenServicio ord1 = new OrdenServicio("ORD-0001", "REPARACION", c1, d1, "Cortocircuito en circuito de alimentación 19V");
        ord1.asignarTecnico(t1, "ADMIN");
        ord1.registrarDiagnostico("Se identificó mosfet quemado en línea principal. Requiere reemplazo y pasta térmica.", 120.00, "ADRIAN");
        ord1.agregarRepuesto(r1, 1);
        registrarOrden(ord1);
    }

    private void actualizarCorrelativos() {
        this.correlativoOrden = ordenes.size() + 1;
        this.correlativoComprobante = comprobantes.size() + 1;
    }

    // --- OPERACIONES CLIENTES ---
    public boolean registrarCliente(Cliente c) {
        if (c == null || !c.validar() || mapaClientes.containsKey(c.getId())) return false;
        clientes.add(c);
        mapaClientes.put(c.getId(), c);
        if (conectadoBaseDatos) {
            clienteDAO.insertar(c);
        }
        guardarRespaldoLocal();
        return true;
    }

    public Cliente buscarClientePorId(String id) {
        if (id == null) return null;
        return mapaClientes.get(id.trim());
    }

    public ArrayList<Cliente> buscarClientesPorNivel(NivelCliente nivel) {
        return clientes.stream()
                .filter(c -> c.getNivel() == nivel)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Cliente> getClientes() { return clientes; }

    // --- OPERACIONES TÉCNICOS ---
    public boolean registrarTecnico(Tecnico t) {
        if (t == null || !t.validar()) return false;
        tecnicos.add(t);
        if (conectadoBaseDatos) {
            tecnicoDAO.insertar(t);
        }
        guardarRespaldoLocal();
        return true;
    }

    public Tecnico buscarTecnicoPorId(String id) {
        return tecnicos.stream()
                .filter(t -> t.getId().equalsIgnoreCase(id.trim()))
                .findFirst()
                .orElse(null);
    }

    public Tecnico sugerirTecnicoDisponible() {
        return tecnicos.stream()
                .filter(Tecnico::isDisponible)
                .min(Comparator.comparingInt(Tecnico::getOrdenesAtendidas))
                .orElse(null);
    }

    public ArrayList<Tecnico> getTecnicos() { return tecnicos; }

    // --- OPERACIONES DISPOSITIVOS ---
    public boolean registrarDispositivo(Dispositivo d) {
        if (d == null || !d.validar()) return false;
        dispositivos.add(d);
        if (conectadoBaseDatos) {
            dispositivoDAO.insertar(d);
        }
        guardarRespaldoLocal();
        return true;
    }

    public Dispositivo buscarDispositivoPorCodigo(String codigo) {
        return dispositivos.stream()
                .filter(d -> d.getCodigo().equalsIgnoreCase(codigo.trim()))
                .findFirst()
                .orElse(null);
    }

    public ArrayList<Dispositivo> getDispositivos() { return dispositivos; }

    // --- OPERACIONES REPUESTOS ---
    public boolean registrarRepuesto(Repuesto r) {
        if (r == null || !r.validar() || mapaRepuestos.containsKey(r.getCodigo())) return false;
        repuestos.add(r);
        mapaRepuestos.put(r.getCodigo(), r);
        if (conectadoBaseDatos) {
            repuestoDAO.insertar(r);
        }
        guardarRespaldoLocal();
        return true;
    }

    public Repuesto buscarRepuestoPorCodigo(String codigo) {
        if (codigo == null) return null;
        return mapaRepuestos.get(codigo.trim().toUpperCase());
    }

    public ArrayList<Repuesto> listarRepuestosCriticos() {
        return repuestos.stream()
                .filter(Repuesto::tieneStockCritico)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public double calcularValorTotalInventario() {
        return repuestos.stream()
                .mapToDouble(r -> r.getPrecioUnitario() * r.getStock())
                .sum();
    }

    public boolean reabastecerRepuesto(String codigo, int cantidad) {
        Repuesto r = buscarRepuestoPorCodigo(codigo);
        if (r == null || cantidad <= 0) return false;
        r.aumentarStock(cantidad);
        if (conectadoBaseDatos) {
            repuestoDAO.actualizar(r);
        }
        guardarRespaldoLocal();
        return true;
    }

    public ArrayList<Repuesto> getRepuestos() { return repuestos; }

    // --- OPERACIONES ÓRDENES DE SERVICIO ---
    public OrdenServicio aperturarOrden(String tipoServicio, Cliente cliente, Dispositivo dispositivo, String falla) {
        String codigo = String.format("ORD-%04d", correlativoOrden++);
        OrdenServicio ord = new OrdenServicio(codigo, tipoServicio, cliente, dispositivo, falla);
        registrarOrden(ord);
        return ord;
    }

    public boolean registrarOrden(OrdenServicio o) {
        if (o == null || !o.validar()) return false;
        ordenes.add(o);
        mapaOrdenes.put(o.getCodigo(), o);
        if (conectadoBaseDatos) {
            ordenDAO.insertar(o);
        }
        guardarRespaldoLocal();
        return true;
    }

    public OrdenServicio buscarOrdenPorCodigo(String codigo) {
        if (codigo == null) return null;
        return mapaOrdenes.get(codigo.trim().toUpperCase());
    }

    public ArrayList<OrdenServicio> listarOrdenesActivas() {
        return ordenes.stream()
                .filter(o -> !o.estaFinalizada())
                .sorted(Comparator.comparing(OrdenServicio::getCodigo))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<OrdenServicio> buscarOrdenesPorCliente(String docCliente) {
        return ordenes.stream()
                .filter(o -> o.getCliente() != null && o.getCliente().getId().equalsIgnoreCase(docCliente.trim()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public void actualizarOrdenEnBD(OrdenServicio o) {
        if (conectadoBaseDatos && o != null) {
            ordenDAO.actualizar(o);
        }
        guardarRespaldoLocal();
    }

    public boolean asignarTecnicoAOrden(OrdenServicio orden, Tecnico tecnico, String responsable) {
        if (orden == null || tecnico == null) return false;
        orden.asignarTecnico(tecnico, responsable);
        if (conectadoBaseDatos) {
            tecnicoDAO.actualizar(tecnico);
            ordenDAO.actualizar(orden);
        }
        guardarRespaldoLocal();
        return true;
    }

    public boolean incorporarRepuestoAOrden(OrdenServicio orden, Repuesto repuesto, int cantidad) {
        if (orden == null || repuesto == null || cantidad <= 0) return false;
        if (!orden.agregarRepuesto(repuesto, cantidad)) return false;
        if (conectadoBaseDatos) {
            repuestoDAO.actualizar(repuesto);
            ordenDAO.actualizar(orden);
        }
        guardarRespaldoLocal();
        return true;
    }

    public boolean reconectarYInicializarBD() {
        conectadoBaseDatos = DatabaseInitializer.inicializarBaseDeDatos();
        if (conectadoBaseDatos) {
            if (clientes.isEmpty()) {
                cargarDesdeBaseDeDatos();
            } else if (clienteDAO.listarTodos().isEmpty()) {
                sincronizarMemoriaHaciaBD();
            }
            actualizarCorrelativos();
        }
        return conectadoBaseDatos;
    }

    public ArrayList<OrdenServicio> getOrdenes() { return ordenes; }

    // --- OPERACIONES FACTURACIÓN Y COMPROBANTES ---
    public Comprobante emitirComprobante(OrdenServicio orden, TipoComprobante tipo, MetodoPago metodoPago) {
        if (orden == null || orden.estaFinalizada()) return null;

        String serie = (tipo == TipoComprobante.FACTURA) ?
                String.format("F001-%05d", correlativoComprobante++) :
                String.format("B001-%05d", correlativoComprobante++);

        Comprobante comp;
        if (tipo == TipoComprobante.FACTURA) {
            Cliente cli = orden.getCliente();
            String ruc = (cli != null) ? cli.getId() : "20601234567";
            String rs = (cli != null) ? cli.getNombre() : "Empresa General";
            String dir = (cli != null) ? cli.getDireccion() : "Lima, Perú";
            comp = new Factura(serie, orden, metodoPago, ruc, rs, dir);
        } else {
            comp = new Boleta(serie, orden, metodoPago);
        }

        comprobantes.add(comp);
        if (conectadoBaseDatos) {
            comprobanteDAO.insertar(comp);
        }

        // Marcar orden como entregada
        orden.cambiarEstado(EstadoOrden.ENTREGADO, "CAJA", "Orden liquidada y entregada mediante " + metodoPago.getNombre());
        if (orden.getTecnico() != null) {
            orden.getTecnico().registrarServicioCulminado();
            orden.getTecnico().setDisponible(true);
            if (conectadoBaseDatos) {
                tecnicoDAO.actualizar(orden.getTecnico());
            }
        }
        if (orden.getCliente() != null) {
            orden.getCliente().registrarNuevoServicio();
            if (conectadoBaseDatos) {
                clienteDAO.actualizar(orden.getCliente());
            }
        }
        actualizarOrdenEnBD(orden);
        guardarRespaldoLocal();

        notificar("Comprobante Emitido", String.format("Se emitió %s por un total de S/ %.2f", serie, comp.getTotal()));
        return comp;
    }

    public ArrayList<Comprobante> getComprobantes() { return comprobantes; }

    // --- ANALÍTICAS Y STREAMS ---
    public double calcularFacturacionTotal() {
        return comprobantes.stream()
                .mapToDouble(Comprobante::getTotal)
                .sum();
    }

    public double calcularPromedioManoObra() {
        return ordenes.stream()
                .filter(o -> o.getCostoManoObra() > 0)
                .mapToDouble(OrdenServicio::getCostoManoObra)
                .average()
                .orElse(0.0);
    }

    @Override
    public void notificar(String asunto, String mensaje) {
        System.out.printf("  [SISTEMA NOTIFICACIÓN] %s: %s%n", asunto, mensaje);
    }

    public boolean isConectadoBaseDatos() { return conectadoBaseDatos; }
}
