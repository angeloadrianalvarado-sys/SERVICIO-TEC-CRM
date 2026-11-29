package modelo;

import interfaces.IValidable;
import java.io.Serializable;

public class Repuesto implements IValidable, Serializable {
    private static final long serialVersionUID = 1L;
    private String codigo;
    private String nombre;
    private double precioUnitario;
    private int stock;
    private int stockMinimo;

    public Repuesto(String codigo, String nombre, double precioUnitario, int stock, int stockMinimo) {
        this.codigo = (codigo != null) ? codigo.trim() : "";
        this.nombre = (nombre != null) ? nombre.trim() : "";
        this.precioUnitario = Math.max(0.0, precioUnitario);
        this.stock = Math.max(0, stock);
        this.stockMinimo = Math.max(1, stockMinimo);
    }

    public boolean tieneStockCritico() {
        return this.stock <= this.stockMinimo;
    }

    public boolean descontarStock(int cantidad) {
        if (cantidad > 0 && this.stock >= cantidad) {
            this.stock -= cantidad;
            return true;
        }
        return false;
    }

    public void aumentarStock(int cantidad) {
        if (cantidad > 0) {
            this.stock += cantidad;
        }
    }

    @Override
    public boolean validar() {
        return obtenerMensajeError().equals("Datos válidos.");
    }

    @Override
    public String obtenerMensajeError() {
        String errCod = ui.validation.InputValidator.validarSku(codigo);
        if (errCod != null) return errCod;
        String errNom = ui.validation.InputValidator.validarTextoTecnico(nombre, 3, "El nombre del repuesto");
        if (errNom != null) return errNom;
        if (precioUnitario <= 0.0) return "El precio unitario debe ser mayor a S/ 0.00.";
        if (stock < 0) return "El stock no puede ser negativo.";
        if (stockMinimo < 1) return "El stock mínimo debe ser al menos 1.";
        return "Datos válidos.";
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }

    @Override
    public String toString() {
        return String.format("[%s] %-28s | S/ %7.2f | Stock: %3d | Min: %2d %s",
                codigo, nombre, precioUnitario, stock, stockMinimo,
                tieneStockCritico() ? "[ALERTA CRÍTICA]" : "[OK]");
    }
}
