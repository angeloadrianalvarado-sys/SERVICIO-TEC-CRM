package modelo;

import interfaces.IValidable;
import java.io.Serializable;

public abstract class Dispositivo implements IValidable, Serializable {
    private static final long serialVersionUID = 1L;
    protected String codigo;
    protected String marca;
    protected String modelo;
    protected String numeroSerie;
    protected String observaciones;

    public Dispositivo(String codigo, String marca, String modelo, String numeroSerie, String observaciones) {
        this.codigo = (codigo != null) ? codigo.trim() : "";
        this.marca = (marca != null) ? marca.trim() : "";
        this.modelo = (modelo != null) ? modelo.trim() : "";
        this.numeroSerie = (numeroSerie != null) ? numeroSerie.trim() : "";
        this.observaciones = (observaciones != null) ? observaciones.trim() : "";
    }

    public abstract String obtenerTipoDispositivo();
    public abstract String obtenerFichaTecnica();

    @Override
    public boolean validar() {
        return obtenerMensajeError().equals("Datos válidos.");
    }

    @Override
    public String obtenerMensajeError() {
        if (codigo == null || codigo.isEmpty()) return "El código del dispositivo es obligatorio.";
        String errMarca = ui.validation.InputValidator.validarTextoTecnico(marca, 2, "La marca");
        if (errMarca != null) return errMarca;
        String errMod = ui.validation.InputValidator.validarTextoTecnico(modelo, 2, "El modelo");
        if (errMod != null) return errMod;
        String errSerie = ui.validation.InputValidator.validarSerie(numeroSerie);
        if (errSerie != null) return errSerie;
        return "Datos válidos.";
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s (Serie: %s) - %s",
                codigo, marca, modelo, numeroSerie, obtenerTipoDispositivo());
    }
}
