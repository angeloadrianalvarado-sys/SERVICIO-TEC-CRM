package enums;

public enum MetodoPago {
    EFECTIVO("Efectivo"),
    TARJETA_DEBITO("Tarjeta de Débito"),
    TARJETA_CREDITO("Tarjeta de Crédito"),
    YAPE("Yape / BCP"),
    PLIN("Plin / Interbank"),
    TRANSFERENCIA("Transferencia Bancaria");

    private final String nombre;

    MetodoPago(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
