package app;

import database.ConexionBD;
import database.DatabaseInitializer;
import enums.*;
import modelo.*;
import servicio.ServicioTecnicoCRM;
import java.util.ArrayList;
import java.util.Scanner;

public class MenuConsola {
    private final ServicioTecnicoCRM servicio;
    private final Scanner scanner;

    public MenuConsola(ServicioTecnicoCRM servicio) {
        this.servicio = servicio;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        boolean salir = false;
        while (!salir) {
            mostrarEncabezadoPrincipal();
            System.out.print("  Seleccione una opción [0-9]: ");
            if (!scanner.hasNextLine()) {
                salir = true;
                break;
            }
            String op = scanner.nextLine().trim();

            switch (op) {
                case "1" -> moduloClientes();
                case "2" -> moduloTecnicos();
                case "3" -> moduloDispositivosRepuestos();
                case "4" -> moduloAperturaOrden();
                case "5" -> moduloTallerEstados();
                case "6" -> moduloFacturacionLiquidacion();
                case "7" -> moduloPortalCRMCliente();
                case "8" -> moduloReportesAnalitica();
                case "9" -> moduloBaseDatosSQLServer();
                case "0" -> {
                    System.out.println("\n  ¡Gracias por utilizar SERVICIO-TEC CRM! Cerrando sistema de forma segura...");
                    salir = true;
                }
                default -> System.out.println("  [ERROR] Opción no válida. Intente nuevamente.");
            }
        }
    }

    private void mostrarEncabezadoPrincipal() {
        System.out.println("\n==========================================================================");
        System.out.println("              SISTEMA INTEGRAL DE SERVICIO TÉCNICO & CRM                  ");
        System.out.println("==========================================================================");
        System.out.println("--------------------------------------------------------------------------");
        System.out.println("  [1] GESTIÓN DE CLIENTES            (Alta DNI/RUC, Filtro Nivel Regular/VIP)");
        System.out.println("  [2] GESTIÓN DE TÉCNICOS            (Alta, Asignación balanceada por menor carga)");
        System.out.println("  [3] EQUIPOS Y ALMACÉN DE REPUESTOS (Dispositivos, Stock y Alerta Crítica)");
        System.out.println("  [4] APERTURA DE ORDEN DE SERVICIO  (Reparación / Mantenimiento)");
        System.out.println("  [5] TALLER Y FLUJO DE ESTADOS      (Diagnóstico, Repuestos, Trazabilidad)");
        System.out.println("  [6] FACTURACIÓN Y LIQUIDACIÓN      (Boleta, Factura, Descuento Automático)");
        System.out.println("  [7] PORTAL CRM DE CONSULTA CLIENTE (Rastreo público por DNI / Código Orden)");
        System.out.println("  [8] REPORTES Y ESTADÍSTICAS        (Streams: Facturación, Promedios)");
        System.out.println("  [9] CONEXIÓN A BASE DE DATOS       (SQL Server Test, Sincronización, DDL)");
        System.out.println("  [0] SALIR DEL SISTEMA");
        System.out.println("==========================================================================");
    }

    // 1. CLIENTES
    private void moduloClientes() {
        System.out.println("\n  --- [1] GESTIÓN DE CLIENTES (CRM) ---");
        System.out.println("  1. Registrar Cliente Natural (DNI 8 dígitos)");
        System.out.println("  2. Registrar Cliente Jurídico / Empresa (RUC 11 dígitos)");
        System.out.println("  3. Listar Todos los Clientes (Alfabético)");
        System.out.println("  4. Filtrar Clientes por Nivel (REGULAR / FRECUENTE / VIP)");
        System.out.print("  Seleccione: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> {
                System.out.print("  DNI (8 dígitos): ");
                String dni = scanner.nextLine().trim();
                System.out.print("  Nombre Completo: ");
                String nom = scanner.nextLine().trim();
                System.out.print("  Teléfono: ");
                String tel = scanner.nextLine().trim();
                System.out.print("  Email: ");
                String email = scanner.nextLine().trim();
                System.out.print("  Dirección: ");
                String dir = scanner.nextLine().trim();

                Cliente c = new Cliente(dni, nom, tel, email, dir, "DNI");
                if (c.validar()) {
                    if (servicio.registrarCliente(c)) {
                        System.out.println("  [OK] Cliente natural registrado exitosamente en memoria y SQL Server.");
                    } else {
                        System.out.println("  [ERROR] Ya existe un cliente con ese DNI.");
                    }
                } else {
                    System.out.println("  [ERROR] " + c.obtenerMensajeError());
                }
            }
            case "2" -> {
                System.out.print("  RUC (11 dígitos): ");
                String ruc = scanner.nextLine().trim();
                System.out.print("  Razón Social: ");
                String rs = scanner.nextLine().trim();
                System.out.print("  Teléfono: ");
                String tel = scanner.nextLine().trim();
                System.out.print("  Email: ");
                String email = scanner.nextLine().trim();
                System.out.print("  Dirección Fiscal: ");
                String dir = scanner.nextLine().trim();

                Cliente ce = new Cliente(ruc, rs, tel, email, dir, "RUC");
                if (ce.validar()) {
                    if (servicio.registrarCliente(ce)) {
                        System.out.println("  [OK] Cliente corporativo registrado exitosamente en memoria y SQL Server.");
                    } else {
                        System.out.println("  [ERROR] Ya existe un cliente con ese RUC.");
                    }
                } else {
                    System.out.println("  [ERROR] " + ce.obtenerMensajeError());
                }
            }
            case "3" -> {
                System.out.println("\n  === LISTADO DE CLIENTES (" + servicio.getClientes().size() + ") ===");
                servicio.getClientes().stream()
                        .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
                        .forEach(c -> System.out.printf("  [%s] %-30s | Nivel: %-15s | Servicios: %2d | %s%n",
                                c.getId(), c.getNombre(), c.getNivel().getEtiqueta(), c.getTotalServicios(), c.getEmail()));
            }
            case "4" -> {
                System.out.print("  Seleccione nivel (1: REGULAR, 2: FRECUENTE, 3: VIP): ");
                String n = scanner.nextLine().trim();
                NivelCliente nivel = (n.equals("2")) ? NivelCliente.FRECUENTE : (n.equals("3")) ? NivelCliente.VIP : NivelCliente.REGULAR;
                ArrayList<Cliente> filtrados = servicio.buscarClientesPorNivel(nivel);
                System.out.println("  Clientes en categoría " + nivel.getEtiqueta() + " (" + filtrados.size() + "):");
                filtrados.forEach(c -> System.out.printf("  [%s] %-28s | Descuento: %.0f%%%n",
                        c.getId(), c.getNombre(), c.obtenerPorcentajeDescuento()));
            }
            default -> System.out.println("  Opción no válida.");
        }
    }

    // 2. TÉCNICOS
    private void moduloTecnicos() {
        System.out.println("\n  --- [2] GESTIÓN DE TÉCNICOS ---");
        System.out.println("  1. Registrar Nuevo Técnico Especialista");
        System.out.println("  2. Listar Técnicos y Carga de Trabajo");
        System.out.println("  3. Sugerir Técnico con Menor Carga (Streams)");
        System.out.print("  Seleccione: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> {
                System.out.print("  DNI: ");
                String dni = scanner.nextLine().trim();
                System.out.print("  Nombre: ");
                String nom = scanner.nextLine().trim();
                System.out.print("  Teléfono: ");
                String tel = scanner.nextLine().trim();
                System.out.print("  Email: ");
                String email = scanner.nextLine().trim();
                System.out.print("  Especialidad (ej. Laptops, Apple, Tarjetas Madre): ");
                String esp = scanner.nextLine().trim();

                Tecnico t = new Tecnico(dni, nom, tel, email, esp);
                if (servicio.registrarTecnico(t)) {
                    System.out.println("  [OK] Técnico registrado con éxito en SQL Server.");
                } else {
                    System.out.println("  [ERROR] " + t.obtenerMensajeError());
                }
            }
            case "2" -> {
                System.out.println("\n  === PERSONAL TÉCNICO (" + servicio.getTecnicos().size() + ") ===");
                servicio.getTecnicos().forEach(t -> System.out.printf("  [%s] %-25s | Esp: %-22s | Estado: %-10s | Órdenes: %d%n",
                        t.getId(), t.getNombre(), t.getEspecialidad(), t.isDisponible() ? "DISPONIBLE" : "OCUPADO", t.getOrdenesAtendidas()));
            }
            case "3" -> {
                Tecnico sugerido = servicio.sugerirTecnicoDisponible();
                if (sugerido != null) {
                    System.out.printf("  [SUGERENCIA ALGORÍTMICA] Técnico disponible con menor carga: %s (%s) con %d órdenes atendidas.%n",
                            sugerido.getNombre(), sugerido.getEspecialidad(), sugerido.getOrdenesAtendidas());
                } else {
                    System.out.println("  [AVISO] No hay técnicos disponibles actualmente.");
                }
            }
            default -> System.out.println("  Opción no válida.");
        }
    }

    // 3. DISPOSITIVOS Y REPUESTOS
    private void moduloDispositivosRepuestos() {
        System.out.println("\n  --- [3] INVENTARIO DE REPUESTOS Y DISPOSITIVOS ---");
        System.out.println("  1. Mostrar Catálogo de Repuestos y Alertas de Stock");
        System.out.println("  2. Registrar Nuevo Repuesto en Almacén");
        System.out.println("  3. Listar Dispositivos Registrados en Taller");
        System.out.println("  4. Reabastecer Stock de Repuesto");
        System.out.print("  Seleccione: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> {
                System.out.println("\n  === CATÁLOGO DE REPUESTOS EN ALMACÉN ===");
                servicio.getRepuestos().forEach(System.out::println);
                System.out.printf("  Valor Total Valorizado en Almacén: S/ %.2f%n", servicio.calcularValorTotalInventario());

                ArrayList<Repuesto> criticos = servicio.listarRepuestosCriticos();
                if (!criticos.isEmpty()) {
                    System.out.println("\n  *** ALERTA: " + criticos.size() + " REPUESTOS CON STOCK CRÍTICO O AGOTADO ***");
                    criticos.forEach(r -> System.out.printf("  -> [%s] %s | Stock Actual: %d (Mínimo requerido: %d)%n",
                            r.getCodigo(), r.getNombre(), r.getStock(), r.getStockMinimo()));
                }
            }
            case "2" -> {
                System.out.print("  Código (ej. REP-005): ");
                String cod = scanner.nextLine().trim().toUpperCase();
                System.out.print("  Nombre: ");
                String nom = scanner.nextLine().trim();
                System.out.print("  Precio Unitario (S/): ");
                double pre = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("  Cantidad inicial: ");
                int cant = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("  Stock mínimo de seguridad: ");
                int min = Integer.parseInt(scanner.nextLine().trim());

                Repuesto r = new Repuesto(cod, nom, pre, cant, min);
                if (servicio.registrarRepuesto(r)) {
                    System.out.println("  [OK] Repuesto incorporado con éxito a SQL Server.");
                } else {
                    System.out.println("  [ERROR] " + r.obtenerMensajeError());
                }
            }
            case "3" -> {
                System.out.println("\n  === DISPOSITIVOS INGRESADOS (" + servicio.getDispositivos().size() + ") ===");
                servicio.getDispositivos().forEach(d -> System.out.println("  " + d.obtenerFichaTecnica()));
            }
            case "4" -> {
                System.out.print("  Código de repuesto a reabastecer: ");
                String cod = scanner.nextLine().trim().toUpperCase();
                Repuesto r = servicio.buscarRepuestoPorCodigo(cod);
                if (r != null) {
                    System.out.print("  Cantidad a sumar: ");
                    int cant = Integer.parseInt(scanner.nextLine().trim());
                    r.aumentarStock(cant);
                    System.out.println("  [OK] Stock actualizado. Nuevo stock: " + r.getStock());
                } else {
                    System.out.println("  [ERROR] Repuesto no encontrado.");
                }
            }
            default -> System.out.println("  Opción no válida.");
        }
    }

    // 4. APERTURA DE ORDEN
    private void moduloAperturaOrden() {
        System.out.println("\n  --- [4] APERTURA DE ORDEN DE SERVICIO ---");
        System.out.print("  Ingrese DNI o RUC del Cliente Titular: ");
        String doc = scanner.nextLine().trim();
        Cliente cliente = servicio.buscarClientePorId(doc);

        if (cliente == null) {
            System.out.println("  [ERROR] Cliente no encontrado. Por favor regístrelo primero en la opción 1.");
            return;
        }

        System.out.printf("  Cliente: %s | Nivel: %s (Descuento asignado: %.0f%%)%n",
                cliente.getNombre(), cliente.getNivel().getEtiqueta(), cliente.obtenerPorcentajeDescuento());

        System.out.println("\n  Tipo de Dispositivo a ingresar:");
        System.out.println("  1. Laptop / Computadora Portátil");
        System.out.println("  2. Smartphone / Celular");
        System.out.print("  Seleccione [1-2]: ");
        String tipoD = scanner.nextLine().trim();

        System.out.print("  Marca (ej. ASUS, Dell, Lenovo, Apple, Samsung): ");
        String marca = scanner.nextLine().trim();
        System.out.print("  Modelo: ");
        String modelo = scanner.nextLine().trim();
        System.out.print("  Número de Serie: ");
        String serie = scanner.nextLine().trim();
        System.out.print("  Observaciones estéticas / Accesorios dejados: ");
        String obs = scanner.nextLine().trim();

        String codDisp = "DISP-" + (servicio.getDispositivos().size() + 1);
        Dispositivo dispositivo;
        if (tipoD.equals("2")) {
            System.out.print("  IMEI (15 dígitos): ");
            String imei = scanner.nextLine().trim();
            dispositivo = new Smartphone(codDisp, marca, modelo, serie, obs, imei, 90);
        } else {
            dispositivo = new Laptop(codDisp, marca, modelo, serie, obs, true, false);
        }
        servicio.registrarDispositivo(dispositivo);

        System.out.print("\n  Tipo de Servicio (1: REPARACIÓN CORRECTIVA, 2: MANTENIMIENTO PREVENTIVO): ");
        String tsOp = scanner.nextLine().trim();
        String tipoServicio = tsOp.equals("2") ? "MANTENIMIENTO" : "REPARACION";

        System.out.print("  Descripción de la falla reportada por el cliente: ");
        String falla = scanner.nextLine().trim();

        OrdenServicio orden = servicio.aperturarOrden(tipoServicio, cliente, dispositivo, falla);
        System.out.println("\n  ========================================================");
        System.out.println("  ¡ORDEN DE SERVICIO APERTURADA EXITOSAMENTE!");
        System.out.printf("  CÓDIGO ASIGNADO : %s%n", orden.getCodigo());
        System.out.printf("  CLIENTE         : %s%n", cliente.getNombre());
        System.out.printf("  EQUIPO          : %s%n", dispositivo.toString());
        System.out.printf("  ESTADO INICIAL  : %s%n", orden.getEstadoActual().getDescripcion());
        System.out.println("========================================================");
    }

    // 5. TALLER Y ESTADOS
    private void moduloTallerEstados() {
        System.out.println("\n  --- [5] TALLER Y FLUJO DE ESTADOS ---");
        System.out.println("  1. Listar Órdenes Activas en Taller");
        System.out.println("  2. Asignar Técnico Responsable");
        System.out.println("  3. Registrar Diagnóstico Técnico y Mano de Obra");
        System.out.println("  4. Agregar Repuesto / Insumo desde Almacén");
        System.out.println("  5. Cambiar Estado de una Orden");
        System.out.println("  6. Ver Hoja Técnica Completa e Historial");
        System.out.print("  Seleccione: ");
        String sub = scanner.nextLine().trim();

        switch (sub) {
            case "1" -> {
                ArrayList<OrdenServicio> activas = servicio.listarOrdenesActivas();
                System.out.println("\n  === ÓRDENES ACTIVAS EN TALLER (" + activas.size() + ") ===");
                activas.forEach(o -> System.out.printf("  [%s] %-14s | %-20s | %-22s | Estado: %s%n",
                        o.getCodigo(), o.getTipoServicio(),
                        (o.getCliente() != null) ? o.getCliente().getNombre() : "Sin cliente",
                        (o.getDispositivo() != null) ? o.getDispositivo().getMarca() + " " + o.getDispositivo().getModelo() : "Sin disp",
                        o.getEstadoActual().getDescripcion()));
            }
            case "2" -> {
                System.out.print("  Código de Orden: ");
                String cod = scanner.nextLine().trim().toUpperCase();
                OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
                if (o == null) { System.out.println("  [ERROR] Orden no encontrada."); return; }

                System.out.print("  DNI del Técnico a asignar: ");
                String dniTec = scanner.nextLine().trim();
                Tecnico tec = servicio.buscarTecnicoPorId(dniTec);
                if (tec != null) {
                    o.asignarTecnico(tec, "JEFE_TALLER");
                    servicio.actualizarOrdenEnBD(o);
                    System.out.println("  [OK] Técnico " + tec.getNombre() + " asignado exitosamente.");
                } else {
                    System.out.println("  [ERROR] Técnico no encontrado.");
                }
            }
            case "3" -> {
                System.out.print("  Código de Orden: ");
                String cod = scanner.nextLine().trim().toUpperCase();
                OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
                if (o == null) { System.out.println("  [ERROR] Orden no encontrada."); return; }

                System.out.print("  Diagnóstico técnico emitido: ");
                String diag = scanner.nextLine().trim();
                System.out.print("  Costo de Mano de Obra (S/): ");
                double mo = Double.parseDouble(scanner.nextLine().trim());

                o.registrarDiagnostico(diag, mo, (o.getTecnico() != null) ? o.getTecnico().getNombre() : "TECNICO");
                servicio.actualizarOrdenEnBD(o);
                System.out.println("  [OK] Diagnóstico registrado. Subtotal actual: S/ " + o.calcularSubtotal());
            }
            case "4" -> {
                System.out.print("  Código de Orden: ");
                String cod = scanner.nextLine().trim().toUpperCase();
                OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
                if (o == null) { System.out.println("  [ERROR] Orden no encontrada."); return; }

                System.out.print("  Código de repuesto a incorporar: ");
                String codRep = scanner.nextLine().trim().toUpperCase();
                Repuesto r = servicio.buscarRepuestoPorCodigo(codRep);
                if (r == null) { System.out.println("  [ERROR] Repuesto no encontrado en catálogo."); return; }

                System.out.print("  Cantidad requerida: ");
                int cant = Integer.parseInt(scanner.nextLine().trim());

                if (o.agregarRepuesto(r, cant)) {
                    servicio.actualizarOrdenEnBD(o);
                    System.out.printf("  [OK] Repuesto %s agregado a la orden. Nuevo subtotal: S/ %.2f%n",
                            r.getNombre(), o.calcularSubtotal());
                } else {
                    System.out.println("  [ERROR] Stock insuficiente en almacén (Disponible: " + r.getStock() + ")");
                }
            }
            case "5" -> {
                System.out.print("  Código de Orden: ");
                String cod = scanner.nextLine().trim().toUpperCase();
                OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
                if (o == null) { System.out.println("  [ERROR] Orden no encontrada."); return; }

                System.out.println("  Estados disponibles:");
                System.out.println("  1. RECIBIDO | 2. EN_DIAGNOSTICO | 3. ESPERA_REPUESTOS | 4. EN_REPARACION | 5. LISTO_ENTREGA | 6. CANCELADO");
                System.out.print("  Seleccione nuevo estado [1-6]: ");
                String estOp = scanner.nextLine().trim();
                EstadoOrden nuevo = switch (estOp) {
                    case "2" -> EstadoOrden.EN_DIAGNOSTICO;
                    case "3" -> EstadoOrden.ESPERA_REPUESTOS;
                    case "4" -> EstadoOrden.EN_REPARACION;
                    case "5" -> EstadoOrden.LISTO_ENTREGA;
                    case "6" -> EstadoOrden.CANCELADO;
                    default -> EstadoOrden.RECIBIDO;
                };

                System.out.print("  Motivo / Observación del cambio: ");
                String mot = scanner.nextLine().trim();
                o.cambiarEstado(nuevo, "OPERADOR", mot);
                servicio.actualizarOrdenEnBD(o);
                System.out.println("  [OK] Estado actualizado a: " + nuevo.getDescripcion());
            }
            case "6" -> {
                System.out.print("  Código de Orden: ");
                String cod = scanner.nextLine().trim().toUpperCase();
                OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
                if (o == null) { System.out.println("  [ERROR] Orden no encontrada."); return; }

                System.out.println("\n==========================================================================");
                System.out.println("                     HOJA TÉCNICA DE ORDEN DE SERVICIO                    ");
                System.out.println("==========================================================================");
                System.out.println(" Código Orden   : " + o.getCodigo() + " (" + o.getTipoServicio() + ")");
                System.out.println(" Fecha Ingreso  : " + o.getFechaIngreso());
                System.out.println(" Cliente        : " + ((o.getCliente() != null) ? o.getCliente().getNombre() + " [" + o.getCliente().obtenerDocumentoIdentidad() + "]" : "N/A"));
                System.out.println(" Dispositivo    : " + ((o.getDispositivo() != null) ? o.getDispositivo().obtenerFichaTecnica() : "N/A"));
                System.out.println(" Falla Reportada: " + o.getFallaReportada());
                System.out.println(" Diagnóstico    : " + o.getDiagnosticoTecnico());
                System.out.println(" Técnico Asign. : " + ((o.getTecnico() != null) ? o.getTecnico().getNombre() : "Sin asignar"));
                System.out.println(" Estado Actual  : " + o.getEstadoActual().getDescripcion());
                System.out.println("--------------------------------------------------------------------------");
                System.out.printf(" Mano de Obra   : S/ %8.2f%n", o.getCostoManoObra());
                System.out.println(" Repuestos e Insumos instalados (" + o.getDetalles().size() + "):");
                o.getDetalles().forEach(System.out::println);
                System.out.printf(" Sub-Total Base : S/ %8.2f%n", o.calcularSubtotal());
                System.out.printf(" Descuento CRM  : -S/ %7.2f (Nivel: %s)%n", o.obtenerMontoDescuento(), (o.getCliente() != null) ? o.getCliente().getNivel().getEtiqueta() : "0%");
                System.out.printf(" TOTAL ESTIMADO : S/ %8.2f%n", o.calcularTotal());
                System.out.println("--------------------------------------------------------------------------");
                System.out.println(" HISTORIAL DE AUDITORÍA Y TRAZABILIDAD:");
                o.getHistorial().forEach(h -> System.out.println("   " + h.toString()));
                System.out.println("==========================================================================");
            }
            default -> System.out.println("  Opción no válida.");
        }
    }

    // 6. FACTURACIÓN
    private void moduloFacturacionLiquidacion() {
        System.out.println("\n  --- [6] FACTURACIÓN Y LIQUIDACIÓN FISCAL ---");
        System.out.print("  Ingrese Código de la Orden a liquidar: ");
        String cod = scanner.nextLine().trim().toUpperCase();
        OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);

        if (o == null) {
            System.out.println("  [ERROR] Orden no encontrada.");
            return;
        }

        if (o.estaFinalizada()) {
            System.out.println("  [AVISO] Esta orden ya se encuentra entregada o cancelada.");
            return;
        }

        System.out.printf("  Orden: %s | Cliente: %s | Nivel: %s%n",
                o.getCodigo(), o.getCliente().getNombre(), o.getCliente().getNivel().getEtiqueta());
        System.out.printf("  Subtotal: S/ %.2f | Descuento: -S/ %.2f | TOTAL A PAGAR: S/ %.2f%n",
                o.calcularSubtotal(), o.obtenerMontoDescuento(), o.calcularTotal());

        System.out.print("\n  Tipo de Comprobante (1: BOLETA DE VENTA, 2: FACTURA ELECTRÓNICA): ");
        String tcOp = scanner.nextLine().trim();
        TipoComprobante tipoComp = tcOp.equals("2") ? TipoComprobante.FACTURA : TipoComprobante.BOLETA;

        System.out.println("  Método de Pago:");
        System.out.println("  1. EFECTIVO | 2. TARJETA_DEBITO | 3. TARJETA_CREDITO | 4. YAPE | 5. PLIN | 6. TRANSFERENCIA");
        System.out.print("  Seleccione [1-6]: ");
        String mpOp = scanner.nextLine().trim();
        MetodoPago metodo = switch (mpOp) {
            case "2" -> MetodoPago.TARJETA_DEBITO;
            case "3" -> MetodoPago.TARJETA_CREDITO;
            case "4" -> MetodoPago.YAPE;
            case "5" -> MetodoPago.PLIN;
            case "6" -> MetodoPago.TRANSFERENCIA;
            default -> MetodoPago.EFECTIVO;
        };

        Comprobante comp = servicio.emitirComprobante(o, tipoComp, metodo);
        if (comp != null) {
            System.out.println("\n" + comp.generarDetalleImpreso());
            System.out.println("  [OK] Comprobante guardado en base de datos SQL Server y orden cerrada.");
        } else {
            System.out.println("  [ERROR] No se pudo emitir el comprobante.");
        }
    }

    // 7. PORTAL CRM CLIENTE
    private void moduloPortalCRMCliente() {
        System.out.println("\n  --- [7] PORTAL CRM - CONSULTA PÚBLICA DEL CLIENTE ---");
        System.out.print("  Ingrese su Código de Orden (ej. ORD-0001): ");
        String cod = scanner.nextLine().trim().toUpperCase();
        System.out.print("  Ingrese su DNI o RUC registrado: ");
        String doc = scanner.nextLine().trim();

        OrdenServicio o = servicio.buscarOrdenPorCodigo(cod);
        if (o == null) {
            System.out.println("  [AVISO] No se encontró ninguna orden con el código: " + cod);
            return;
        }

        if (o.getCliente() == null || !o.getCliente().getId().equalsIgnoreCase(doc)) {
            System.out.println("  [SEGURIDAD] El documento de identidad no coincide con el titular de la orden.");
            return;
        }

        System.out.println("\n  ========================================================");
        System.out.println("           ESTADO DE SU EQUIPO EN SERVICIO TÉCNICO        ");
        System.out.println("  ========================================================");
        System.out.println("  Código Orden    : " + o.getCodigo());
        System.out.println("  Titular         : " + o.getCliente().getNombre());
        System.out.println("  Equipo          : " + o.getDispositivo().toString());
        System.out.println("  Estado Actual   : [" + o.getEstadoActual().getDescripcion() + "]");
        System.out.println("  Diagnóstico     : " + o.getDiagnosticoTecnico());
        System.out.printf("  Total Liquidado : S/ %.2f%n", o.calcularTotal());
        System.out.println("  Técnico a cargo : " + ((o.getTecnico() != null) ? o.getTecnico().getNombre() : "En asignación"));
        System.out.println("  ========================================================");
    }

    // 8. REPORTES
    private void moduloReportesAnalitica() {
        System.out.println("\n  --- [8] REPORTES Y ESTADÍSTICAS GERENCIALES (STREAMS) ---");
        System.out.printf("  Total Facturado en Comprobantes : S/ %10.2f%n", servicio.calcularFacturacionTotal());
        System.out.printf("  Promedio Costo de Mano de Obra  : S/ %10.2f%n", servicio.calcularPromedioManoObra());
        System.out.printf("  Total Órdenes Registradas       : %d%n", servicio.getOrdenes().size());
        System.out.printf("  Total Órdenes Activas en Taller : %d%n", servicio.listarOrdenesActivas().size());
        System.out.printf("  Valor Total del Inventario      : S/ %10.2f%n", servicio.calcularValorTotalInventario());
        System.out.printf("  Repuestos con Alerta Crítica    : %d%n", servicio.listarRepuestosCriticos().size());
    }

    // 9. SQL SERVER
    private void moduloBaseDatosSQLServer() {
        System.out.println("\n  --- [9] CONEXIÓN A BASE DE DATOS SQL SERVER ---");
        System.out.println("  Servidor        : " + ConexionBD.getServidor());
        System.out.println("  Base de Datos   : " + ConexionBD.getBaseDatos());
        System.out.println("  Usuario SQL     : " + ConexionBD.getUsuario());
        System.out.println("  Estado Conexión : " + (ConexionBD.probarConexion() ? "[CONEXIÓN EXITOSA]" : "[FALLO DE CONEXIÓN]"));

        System.out.println("\n  1. Probar Conexión nuevamente");
        System.out.println("  2. Ejecutar DDL / Inicializar Tablas");
        System.out.print("  Seleccione [1-2]: ");
        String sub = scanner.nextLine().trim();

        if (sub.equals("1")) {
            if (ConexionBD.probarConexion()) {
                System.out.println("  [OK] Conexión establecida con éxito a Microsoft SQL Server.");
            } else {
                System.out.println("  [ERROR] No se pudo conectar a SQL Server.");
            }
        } else if (sub.equals("2")) {
            if (DatabaseInitializer.inicializarBaseDeDatos()) {
                System.out.println("  [OK] Tablas DDL inicializadas correctamente en SQL Server.");
            } else {
                System.out.println("  [ERROR] Error al crear tablas.");
            }
        }
    }
}
