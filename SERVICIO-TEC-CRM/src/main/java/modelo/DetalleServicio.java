package modelo;

import java.io.Serializable;

public class DetalleServicio implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idDetalle;
    private Repuesto repuesto;
    private int cantidad;
    private double precioAplicado;

    public DetalleServicio(String idDetalle, Repuesto repuesto, int cantidad) {
        this.idDetalle = idDetalle;
        this.repuesto = repuesto;
        this.cantidad = Math.max(1, cantidad);
        this.precioAplicado = (repuesto != null) ? repuesto.getPrecioUnitario() : 0.0;
    }

    public DetalleServicio(String idDetalle, Repuesto repuesto, int cantidad, double precioAplicado) {
        this.idDetalle = idDetalle;
        this.repuesto = repuesto;
        this.cantidad = Math.max(1, cantidad);
        this.precioAplicado = Math.max(0.0, precioAplicado);
    }

    public double calcularSubtotal() {
        return this.precioAplicado * this.cantidad;
    }

    public String getIdDetalle() { return idDetalle; }
    public Repuesto getRepuesto() { return repuesto; }
    public int getCantidad() { return cantidad; }
    public double getPrecioAplicado() { return precioAplicado; }

    @Override
    public String toString() {
        String nombreItem = (repuesto != null) ? repuesto.getNombre() : "Item de servicio";
        return String.format("  - %-30s x %2d | P.Unit: S/ %7.2f | Subtotal: S/ %7.2f",
                nombreItem, cantidad, precioAplicado, calcularSubtotal());
    }
}
