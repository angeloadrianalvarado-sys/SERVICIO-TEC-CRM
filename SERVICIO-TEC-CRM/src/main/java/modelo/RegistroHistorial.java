package modelo;

import enums.EstadoOrden;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegistroHistorial implements Serializable {
    private static final long serialVersionUID = 1L;
    private String fechaHora;
    private EstadoOrden estado;
    private String responsable;
    private String observacion;

    public RegistroHistorial(EstadoOrden estado, String responsable, String observacion) {
        this.fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        this.estado = estado;
        this.responsable = (responsable != null) ? responsable : "SISTEMA";
        this.observacion = (observacion != null) ? observacion : "";
    }

    public RegistroHistorial(String fechaHora, EstadoOrden estado, String responsable, String observacion) {
        this.fechaHora = fechaHora;
        this.estado = estado;
        this.responsable = responsable;
        this.observacion = observacion;
    }

    public String getFechaHora() { return fechaHora; }
    public EstadoOrden getEstado() { return estado; }
    public String getResponsable() { return responsable; }
    public String getObservacion() { return observacion; }

    @Override
    public String toString() {
        return String.format("[%s] %-18s por %-12s | %s",
                fechaHora, estado.getDescripcion(), responsable, observacion);
    }
}
