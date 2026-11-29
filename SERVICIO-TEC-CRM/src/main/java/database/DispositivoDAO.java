package database;

import interfaces.IRepositorio;
import modelo.Dispositivo;
import modelo.Laptop;
import modelo.Smartphone;
import java.sql.*;
import java.util.ArrayList;

public class DispositivoDAO implements IRepositorio<Dispositivo> {

    @Override
    public boolean insertar(Dispositivo d) {
        String sql = "INSERT INTO Dispositivos (codigo, tipo, marca, modelo, numero_serie, observaciones, extra_cargador, extra_pasta, extra_imei, extra_bateria) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getCodigo());
            ps.setString(2, (d instanceof Laptop) ? "LAPTOP" : "SMARTPHONE");
            ps.setString(3, d.getMarca());
            ps.setString(4, d.getModelo());
            ps.setString(5, d.getNumeroSerie());
            ps.setString(6, d.getObservaciones());

            if (d instanceof Laptop lap) {
                ps.setBoolean(7, lap.isCargadorIncluido());
                ps.setBoolean(8, lap.isRequiereMantenimientoTermico());
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, 100);
            } else if (d instanceof Smartphone cel) {
                ps.setBoolean(7, false);
                ps.setBoolean(8, false);
                ps.setString(9, cel.getImei());
                ps.setInt(10, cel.getSaludBateria());
            } else {
                ps.setBoolean(7, false);
                ps.setBoolean(8, false);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, 100);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR DispositivoDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public Dispositivo buscarPorId(String codigo) {
        String sql = "SELECT * FROM Dispositivos WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearDispositivo(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR DispositivoDAO.buscarPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public ArrayList<Dispositivo> listarTodos() {
        ArrayList<Dispositivo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Dispositivos ORDER BY codigo ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearDispositivo(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR DispositivoDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Dispositivo d) {
        String sql = "UPDATE Dispositivos SET marca=?, modelo=?, numero_serie=?, observaciones=? WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getMarca());
            ps.setString(2, d.getModelo());
            ps.setString(3, d.getNumeroSerie());
            ps.setString(4, d.getObservaciones());
            ps.setString(5, d.getCodigo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR DispositivoDAO.actualizar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM Dispositivos WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR DispositivoDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    private Dispositivo mapearDispositivo(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        if ("SMARTPHONE".equalsIgnoreCase(tipo)) {
            return new Smartphone(
                    rs.getString("codigo"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("numero_serie"),
                    rs.getString("observaciones"),
                    rs.getString("extra_imei"),
                    rs.getInt("extra_bateria")
            );
        } else {
            return new Laptop(
                    rs.getString("codigo"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getString("numero_serie"),
                    rs.getString("observaciones"),
                    rs.getBoolean("extra_cargador"),
                    rs.getBoolean("extra_pasta")
            );
        }
    }
}
