package modelo;

import enums.MetodoPago;
import enums.TipoComprobante;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Comprobante implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String numeroSerie;
    protected String fechaEmision;
    protected OrdenServicio orden;
    protected MetodoPago metodoPago;
    protected double subtotalBase;
    protected double descuentoAplicado;
    protected double subtotalNeto;
    protected double igv;
    protected double total;

    public Comprobante(String numeroSerie, OrdenServicio orden, MetodoPago metodoPago) {
        this.numeroSerie = numeroSerie;
        this.orden = orden;
        this.metodoPago = metodoPago;
        this.fechaEmision = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

        if (orden != null) {
            this.subtotalBase = orden.calcularSubtotal();
            this.descuentoAplicado = orden.obtenerMontoDescuento();
            this.total = orden.calcularTotal();
            this.subtotalNeto = this.total / 1.18;
            this.igv = this.total - this.subtotalNeto;
        }
    }

    public Comprobante(String numeroSerie, String fechaEmision, OrdenServicio orden, MetodoPago metodoPago,
                       double subtotalBase, double descuentoAplicado, double subtotalNeto, double igv, double total) {
        this.numeroSerie = numeroSerie;
        this.fechaEmision = fechaEmision;
        this.orden = orden;
        this.metodoPago = metodoPago;
        this.subtotalBase = subtotalBase;
        this.descuentoAplicado = descuentoAplicado;
        this.subtotalNeto = subtotalNeto;
        this.igv = igv;
        this.total = total;
    }

    public abstract TipoComprobante obtenerTipoComprobante();
    public abstract String generarDetalleImpreso();

    public String getNumeroSerie() { return numeroSerie; }
    public String getFechaEmision() { return fechaEmision; }
    public OrdenServicio getOrden() { return orden; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public double getSubtotalBase() { return subtotalBase; }
    public double getDescuentoAplicado() { return descuentoAplicado; }
    public double getSubtotalNeto() { return subtotalNeto; }
    public double getIgv() { return igv; }
    public double getTotal() { return total; }
}
