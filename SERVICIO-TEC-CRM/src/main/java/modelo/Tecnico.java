package modelo;

public class Tecnico extends Persona {
    private String especialidad;
    private boolean disponible;
    private int ordenesAtendidas;

    public Tecnico(String id, String nombre, String telefono, String email, String especialidad) {
        super(id, nombre, telefono, email);
        this.especialidad = (especialidad != null) ? especialidad.trim() : "General";
        this.disponible = true;
        this.ordenesAtendidas = 0;
    }

    public Tecnico(String id, String nombre, String telefono, String email, String especialidad, boolean disponible, int ordenesAtendidas) {
        super(id, nombre, telefono, email);
        this.especialidad = especialidad;
        this.disponible = disponible;
        this.ordenesAtendidas = ordenesAtendidas;
    }

    public void registrarServicioCulminado() {
        this.ordenesAtendidas++;
    }

    @Override
    public String obtenerRol() {
        return "TECNICO ESPECIALISTA (" + especialidad + ")";
    }

    @Override
    public String obtenerDocumentoIdentidad() {
        return "DNI: " + id;
    }

    @Override
    public boolean validar() {
        return obtenerMensajeError().equals("Datos válidos.");
    }

    @Override
    public String obtenerMensajeError() {
        String errDni = ui.validation.InputValidator.validarDni(id);
        if (errDni != null) return errDni;

        String errNom = ui.validation.InputValidator.validarNombre(nombre, "El nombre del técnico");
        if (errNom != null) return errNom;

        String errTel = ui.validation.InputValidator.validarTelefono(telefono);
        if (errTel != null) return errTel;

        String errMail = ui.validation.InputValidator.validarEmail(email);
        if (errMail != null) return errMail;

        String errEsp = ui.validation.InputValidator.validarTextoTecnico(especialidad, 3, "La especialidad");
        if (errEsp != null) return errEsp;

        return "Datos válidos.";
    }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public int getOrdenesAtendidas() { return ordenesAtendidas; }
    public void setOrdenesAtendidas(int ordenesAtendidas) { this.ordenesAtendidas = ordenesAtendidas; }
}
