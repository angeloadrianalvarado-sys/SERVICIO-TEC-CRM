package enums;

public enum TipoComprobante {
    BOLETA("Boleta de Venta Electrónica"),
    FACTURA("Factura Electrónica");

    private final String descripcion;

    TipoComprobante(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
