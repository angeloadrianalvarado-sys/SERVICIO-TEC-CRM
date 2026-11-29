package database;

import interfaces.IRepositorio;
import modelo.Tecnico;
import java.sql.*;
import java.util.ArrayList;

public class TecnicoDAO implements IRepositorio<Tecnico> {

    @Override
    public boolean insertar(Tecnico t) {
        String sql = "INSERT INTO Tecnicos (id, nombre, telefono, email, especialidad, disponible, ordenes_atendidas) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getNombre());
            ps.setString(3, t.getTelefono());
            ps.setString(4, t.getEmail());
            ps.setString(5, t.getEspecialidad());
            ps.setBoolean(6, t.isDisponible());
            ps.setInt(7, t.getOrdenesAtendidas());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR TecnicoDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public Tecnico buscarPorId(String id) {
        String sql = "SELECT * FROM Tecnicos WHERE id = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearTecnico(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR TecnicoDAO.buscarPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public ArrayList<Tecnico> listarTodos() {
        ArrayList<Tecnico> lista = new ArrayList<>();
        String sql = "SELECT * FROM Tecnicos ORDER BY nombre ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearTecnico(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR TecnicoDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Tecnico t) {
        String sql = "UPDATE Tecnicos SET nombre=?, telefono=?, email=?, especialidad=?, disponible=?, ordenes_atendidas=? WHERE id=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getNombre());
            ps.setString(2, t.getTelefono());
            ps.setString(3, t.getEmail());
            ps.setString(4, t.getEspecialidad());
            ps.setBoolean(5, t.isDisponible());
            ps.setInt(6, t.getOrdenesAtendidas());
            ps.setString(7, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR TecnicoDAO.actualizar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String id) {
        String sql = "DELETE FROM Tecnicos WHERE id=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR TecnicoDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    private Tecnico mapearTecnico(ResultSet rs) throws SQLException {
        return new Tecnico(
                rs.getString("id"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("especialidad"),
                rs.getBoolean("disponible"),
                rs.getInt("ordenes_atendidas")
        );
    }
}
