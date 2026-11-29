package modelo;

import enums.EstadoOrden;
import interfaces.ICalculable;
import interfaces.IValidable;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class OrdenServicio implements ICalculable, IValidable, Serializable {
    private static final long serialVersionUID = 1L;
    private String codigo;
    private String fechaIngreso;
    private String tipoServicio; // REPARACION, MANTENIMIENTO
    private String fallaReportada;
    private String diagnosticoTecnico;
    private double costoManoObra;
    private EstadoOrden estadoActual;

    // Relaciones de AGREGACIÓN (existen independientemente)
    private Cliente cliente;
    private Tecnico tecnico;
    private Dispositivo dispositivo;

    // Relaciones de COMPOSICIÓN (pertenecen exclusivamente a esta orden)
    private ArrayList<DetalleServicio> detalles;
    private ArrayList<RegistroHistorial> historial;

    public OrdenServicio(String codigo, String tipoServicio, Cliente cliente, Dispositivo dispositivo, String fallaReportada) {
        this.codigo = codigo;
        this.tipoServicio = (tipoServicio != null) ? tipoServicio.toUpperCase().trim() : "REPARACION";
        this.cliente = cliente;
        this.dispositivo = dispositivo;
        this.fallaReportada = (fallaReportada != null) ? fallaReportada.trim() : "";
        this.diagnosticoTecnico = "Pendiente de diagnóstico";
        this.costoManoObra = 0.0;
        this.estadoActual = EstadoOrden.RECIBIDO;
        this.fechaIngreso = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        this.detalles = new ArrayList<>();
        this.historial = new ArrayList<>();

        // Historial inicial
        this.historial.add(new RegistroHistorial(EstadoOrden.RECIBIDO, "RECEPCION", "Orden aperturada en taller"));
    }

    public OrdenServicio(String codigo, String fechaIngreso, String tipoServicio, String fallaReportada,
                         String diagnosticoTecnico, double costoManoObra, EstadoOrden estadoActual,
                         Cliente cliente, Tecnico tecnico, Dispositivo dispositivo) {
        this.codigo = codigo;
        this.fechaIngreso = fechaIngreso;
        this.tipoServicio = tipoServicio;
        this.fallaReportada = fallaReportada;
        this.diagnosticoTecnico = diagnosticoTecnico;
        this.costoManoObra = costoManoObra;
        this.estadoActual = estadoActual;
        this.cliente = cliente;
        this.tecnico = tecnico;
        this.dispositivo = dispositivo;

        this.detalles = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    // Transición de máquina de estados con auditoría
    public void cambiarEstado(EstadoOrden nuevoEstado, String responsable, String motivo) {
        this.estadoActual = nuevoEstado;
        this.historial.add(new RegistroHistorial(nuevoEstado, responsable, motivo));
    }

    // Asignación de técnico
    public void asignarTecnico(Tecnico tecnicoAsignado, String responsable) {
        this.tecnico = tecnicoAsignado;
        if (tecnicoAsignado != null) {
            tecnicoAsignado.setDisponible(false);
            cambiarEstado(EstadoOrden.EN_DIAGNOSTICO, responsable, "Asignado a especialista: " + tecnicoAsignado.getNombre());
        }
    }

    // Registro de diagnóstico y mano de obra
    public void registrarDiagnostico(String diagnostico, double manoObra, String responsable) {
        this.diagnosticoTecnico = diagnostico;
        this.costoManoObra = Math.max(0.0, manoObra);
        cambiarEstado(EstadoOrden.EN_REPARACION, responsable, "Diagnóstico emitido: " + diagnostico);
    }

    // Composición: agregar detalle (repuesto) a la orden
    public boolean agregarRepuesto(Repuesto repuesto, int cantidad) {
        if (repuesto != null && repuesto.descontarStock(cantidad)) {
            String idDetalle = "DET-" + codigo + "-" + (detalles.size() + 1);
            DetalleServicio det = new DetalleServicio(idDetalle, repuesto, cantidad);
            detalles.add(det);
            cambiarEstado(EstadoOrden.EN_REPARACION, "TALLER", "Se incorporó repuesto: " + repuesto.getNombre() + " (Cant: " + cantidad + ")");
            return true;
        }
        return false;
    }

    public void agregarDetalleExistente(DetalleServicio det) {
        if (det != null) {
            detalles.add(det);
        }
    }

    public void agregarHistorialExistente(RegistroHistorial h) {
        if (h != null) {
            historial.add(h);
        }
    }

    @Override
    public double calcularSubtotal() {
        double subtotalRepuestos = detalles.stream()
                .mapToDouble(DetalleServicio::calcularSubtotal)
                .sum();
        return this.costoManoObra + subtotalRepuestos;
    }

    @Override
    public double calcularTotal() {
        double subtotal = calcularSubtotal();
        double porcentaje = (cliente != null) ? cliente.obtenerPorcentajeDescuento() : 0.0;
        return aplicarDescuento(porcentaje);
    }

    @Override
    public double aplicarDescuento(double porcentaje) {
        double subtotal = calcularSubtotal();
        double descuento = subtotal * (porcentaje / 100.0);
        return Math.max(0.0, subtotal - descuento);
    }

    public double obtenerMontoDescuento() {
        double subtotal = calcularSubtotal();
        double porcentaje = (cliente != null) ? cliente.obtenerPorcentajeDescuento() : 0.0;
        return subtotal * (porcentaje / 100.0);
    }

    public boolean estaFinalizada() {
        return estadoActual == EstadoOrden.ENTREGADO || estadoActual == EstadoOrden.CANCELADO;
    }

    @Override
    public boolean validar() {
        return obtenerMensajeError().equals("Datos válidos.");
    }

    @Override
    public String obtenerMensajeError() {
        if (codigo == null || codigo.isEmpty()) return "La orden debe contar con código.";
        if (cliente == null) return "Debe seleccionar un cliente titular.";
        if (dispositivo == null || !dispositivo.validar()) {
            return (dispositivo != null) ? dispositivo.obtenerMensajeError() : "Debe registrar un dispositivo válido.";
        }
        String errFalla = ui.validation.InputValidator.validarTextoTecnico(fallaReportada, 5, "La falla reportada");
        if (errFalla != null) return errFalla;
        return "Datos válidos.";
    }

    public String getCodigo() { return codigo; }
    public String getFechaIngreso() { return fechaIngreso; }
    public String getTipoServicio() { return tipoServicio; }
    public String getFallaReportada() { return fallaReportada; }
    public String getDiagnosticoTecnico() { return diagnosticoTecnico; }
    public double getCostoManoObra() { return costoManoObra; }
    public EstadoOrden getEstadoActual() { return estadoActual; }
    public Cliente getCliente() { return cliente; }
    public Tecnico getTecnico() { return tecnico; }
    public Dispositivo getDispositivo() { return dispositivo; }
    public ArrayList<DetalleServicio> getDetalles() { return detalles; }
    public ArrayList<RegistroHistorial> getHistorial() { return historial; }

    public void setDiagnosticoTecnico(String diagnosticoTecnico) { this.diagnosticoTecnico = diagnosticoTecnico; }
    public void setCostoManoObra(double costoManoObra) { this.costoManoObra = costoManoObra; }
    public void setEstadoActual(EstadoOrden estadoActual) { this.estadoActual = estadoActual; }
    public void setTecnico(Tecnico tecnico) { this.tecnico = tecnico; }
}
