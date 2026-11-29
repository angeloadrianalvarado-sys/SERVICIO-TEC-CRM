package modelo;

import interfaces.IValidable;
import java.io.Serializable;

public abstract class Persona implements IValidable, Serializable {
    private static final long serialVersionUID = 1L;
    protected String id;
    protected String nombre;
    protected String telefono;
    protected String email;

    public Persona(String id, String nombre, String telefono, String email) {
        this.id = (id != null) ? id.trim() : "";
        this.nombre = (nombre != null) ? nombre.trim() : "";
        this.telefono = (telefono != null) ? telefono.trim() : "";
        this.email = (email != null) ? email.trim() : "";
    }

    public abstract String obtenerRol();
    public abstract String obtenerDocumentoIdentidad();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return String.format("[%s] %s | Tel: %s | Email: %s | Rol: %s",
                id, nombre, telefono, email, obtenerRol());
    }
}
