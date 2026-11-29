package enums;

public enum NivelCliente {
    REGULAR("Cliente Regular", 0.0),
    FRECUENTE("Cliente Frecuente", 10.0),
    VIP("Cliente Corporativo VIP", 20.0);

    private final String etiqueta;
    private final double porcentajeDescuento;

    NivelCliente(String etiqueta, double porcentajeDescuento) {
        this.etiqueta = etiqueta;
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }
}
