package database;

import enums.NivelCliente;
import interfaces.IRepositorio;
import modelo.Cliente;
import java.sql.*;
import java.util.ArrayList;

public class ClienteDAO implements IRepositorio<Cliente> {

    @Override
    public boolean insertar(Cliente c) {
        String sql = "INSERT INTO Clientes (id, nombre, telefono, email, direccion, tipo_documento, total_servicios, nivel) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getId());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getDireccion());
            ps.setString(6, c.getTipoDocumento());
            ps.setInt(7, c.getTotalServicios());
            ps.setString(8, c.getNivel().name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR ClienteDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public Cliente buscarPorId(String id) {
        String sql = "SELECT * FROM Clientes WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR ClienteDAO.buscarPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public ArrayList<Cliente> listarTodos() {
        ArrayList<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM Clientes ORDER BY nombre ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR ClienteDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Cliente c) {
        String sql = "UPDATE Clientes SET nombre=?, telefono=?, email=?, direccion=?, tipo_documento=?, total_servicios=?, nivel=? WHERE id=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getDireccion());
            ps.setString(5, c.getTipoDocumento());
            ps.setInt(6, c.getTotalServicios());
            ps.setString(7, c.getNivel().name());
            ps.setString(8, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR ClienteDAO.actualizar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String id) {
        String sql = "DELETE FROM Clientes WHERE id=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR ClienteDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente(
                rs.getString("id"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("direccion"),
                rs.getString("tipo_documento"),
                rs.getInt("total_servicios")
        );
        String nivelStr = rs.getString("nivel");
        if (nivelStr != null) {
            try {
                c.setNivel(NivelCliente.valueOf(nivelStr));
            } catch (IllegalArgumentException ignored) {}
        }
        return c;
    }
}
