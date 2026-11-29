package modelo;

public class Laptop extends Dispositivo {
    private boolean cargadorIncluido;
    private boolean requiereMantenimientoTermico;

    public Laptop(String codigo, String marca, String modelo, String numeroSerie, String observaciones, boolean cargadorIncluido, boolean requiereMantenimientoTermico) {
        super(codigo, marca, modelo, numeroSerie, observaciones);
        this.cargadorIncluido = cargadorIncluido;
        this.requiereMantenimientoTermico = requiereMantenimientoTermico;
    }

    @Override
    public String obtenerTipoDispositivo() {
        return "Laptop / Portátil";
    }

    @Override
    public String obtenerFichaTecnica() {
        return String.format("Laptop %s %s | SN: %s | Cargador: %s | Pasta Térmica: %s",
                marca, modelo, numeroSerie,
                cargadorIncluido ? "SÍ" : "NO",
                requiereMantenimientoTermico ? "SÍ" : "NO");
    }

    public boolean isCargadorIncluido() { return cargadorIncluido; }
    public void setCargadorIncluido(boolean cargadorIncluido) { this.cargadorIncluido = cargadorIncluido; }

    public boolean isRequiereMantenimientoTermico() { return requiereMantenimientoTermico; }
    public void setRequiereMantenimientoTermico(boolean requiereMantenimientoTermico) { this.requiereMantenimientoTermico = requiereMantenimientoTermico; }
}
