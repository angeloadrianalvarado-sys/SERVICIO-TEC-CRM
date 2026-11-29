package modelo;

import enums.NivelCliente;

public class Cliente extends Persona {
    private String direccion;
    private String tipoDocumento;
    private NivelCliente nivel;
    private int totalServicios;

    public Cliente(String id, String nombre, String telefono, String email, String direccion, String tipoDocumento) {
        super(id, nombre, telefono, email);
        this.direccion = (direccion != null) ? direccion.trim() : "";
        this.tipoDocumento = (tipoDocumento != null) ? tipoDocumento.toUpperCase().trim() : "DNI";
        this.totalServicios = 0;
        this.nivel = NivelCliente.REGULAR;
    }

    public Cliente(String id, String nombre, String telefono, String email, String direccion, String tipoDocumento, int totalServicios) {
        this(id, nombre, telefono, email, direccion, tipoDocumento);
        this.totalServicios = Math.max(0, totalServicios);
        actualizarNivelFidelidad();
    }

    public void registrarNuevoServicio() {
        this.totalServicios++;
        actualizarNivelFidelidad();
    }

    public void actualizarNivelFidelidad() {
        if (this.totalServicios >= 4) {
            this.nivel = NivelCliente.VIP;
        } else if (this.totalServicios >= 2) {
            this.nivel = NivelCliente.FRECUENTE;
        } else {
            this.nivel = NivelCliente.REGULAR;
        }
    }

    public double obtenerPorcentajeDescuento() {
        return this.nivel.getPorcentajeDescuento();
    }

    @Override
    public String obtenerRol() {
        return "CLIENTE (" + nivel.getEtiqueta() + ")";
    }

    @Override
    public String obtenerDocumentoIdentidad() {
        return tipoDocumento + ": " + id;
    }

    @Override
    public boolean validar() {
        return obtenerMensajeError().equals("Datos válidos.");
    }

    @Override
    public String obtenerMensajeError() {
        String errDoc = "RUC".equalsIgnoreCase(tipoDocumento)
                ? ui.validation.InputValidator.validarRuc(id)
                : ui.validation.InputValidator.validarDni(id);
        if (errDoc != null) return errDoc;

        String errNom = ui.validation.InputValidator.validarNombre(nombre, "El nombre o razón social");
        if (errNom != null) return errNom;

        String errTel = ui.validation.InputValidator.validarTelefono(telefono);
        if (errTel != null) return errTel;

        String errMail = ui.validation.InputValidator.validarEmail(email);
        if (errMail != null) return errMail;

        String errDir = ui.validation.InputValidator.validarDireccion(direccion);
        if (errDir != null) return errDir;

        return "Datos válidos.";
    }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public NivelCliente getNivel() { return nivel; }
    public void setNivel(NivelCliente nivel) { this.nivel = nivel; }

    public int getTotalServicios() { return totalServicios; }
    public void setTotalServicios(int totalServicios) {
        this.totalServicios = totalServicios;
        actualizarNivelFidelidad();
    }
}
