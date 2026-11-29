package enums;

public enum EstadoOrden {
    RECIBIDO("Recibido en Taller"),
    EN_DIAGNOSTICO("En Diagnóstico Técnico"),
    ESPERA_REPUESTOS("En Espera de Repuestos"),
    EN_REPARACION("En Proceso de Reparación"),
    LISTO_ENTREGA("Listo para Entrega al Cliente"),
    ENTREGADO("Entregado y Liquidado"),
    CANCELADO("Servicio Cancelado");

    private final String descripcion;

    EstadoOrden(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
