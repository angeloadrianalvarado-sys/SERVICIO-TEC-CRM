package database;

import interfaces.IRepositorio;
import modelo.Repuesto;
import java.sql.*;
import java.util.ArrayList;

public class RepuestoDAO implements IRepositorio<Repuesto> {

    @Override
    public boolean insertar(Repuesto r) {
        String sql = "INSERT INTO Repuestos (codigo, nombre, precio_unitario, stock, stock_minimo) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getCodigo());
            ps.setString(2, r.getNombre());
            ps.setDouble(3, r.getPrecioUnitario());
            ps.setInt(4, r.getStock());
            ps.setInt(5, r.getStockMinimo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR RepuestoDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public Repuesto buscarPorId(String codigo) {
        String sql = "SELECT * FROM Repuestos WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearRepuesto(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR RepuestoDAO.buscarPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public ArrayList<Repuesto> listarTodos() {
        ArrayList<Repuesto> lista = new ArrayList<>();
        String sql = "SELECT * FROM Repuestos ORDER BY nombre ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearRepuesto(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR RepuestoDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Repuesto r) {
        String sql = "UPDATE Repuestos SET nombre=?, precio_unitario=?, stock=?, stock_minimo=? WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getNombre());
            ps.setDouble(2, r.getPrecioUnitario());
            ps.setInt(3, r.getStock());
            ps.setInt(4, r.getStockMinimo());
            ps.setString(5, r.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR RepuestoDAO.actualizar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM Repuestos WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR RepuestoDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    private Repuesto mapearRepuesto(ResultSet rs) throws SQLException {
        return new Repuesto(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getDouble("precio_unitario"),
                rs.getInt("stock"),
                rs.getInt("stock_minimo")
        );
    }
}
