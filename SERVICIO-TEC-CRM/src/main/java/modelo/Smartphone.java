package modelo;

public class Smartphone extends Dispositivo {
    private String imei;
    private int saludBateria;

    public Smartphone(String codigo, String marca, String modelo, String numeroSerie, String observaciones, String imei, int saludBateria) {
        super(codigo, marca, modelo, numeroSerie, observaciones);
        this.imei = (imei != null) ? imei.trim() : "";
        this.saludBateria = Math.max(0, Math.min(100, saludBateria));
    }

    @Override
    public String obtenerTipoDispositivo() {
        return "Smartphone / Teléfono Móvil";
    }

    @Override
    public String obtenerFichaTecnica() {
        return String.format("Móvil %s %s | IMEI: %s | Batería: %d%%",
                marca, modelo, imei, saludBateria);
    }

    @Override
    public String obtenerMensajeError() {
        String base = super.obtenerMensajeError();
        if (!"Datos válidos.".equals(base)) return base;
        String errImei = ui.validation.InputValidator.validarImei(imei);
        if (errImei != null) return errImei;
        return "Datos válidos.";
    }

    public String getImei() { return imei; }
    public void setImei(String imei) { this.imei = imei; }

    public int getSaludBateria() { return saludBateria; }
    public void setSaludBateria(int saludBateria) { this.saludBateria = saludBateria; }
}
