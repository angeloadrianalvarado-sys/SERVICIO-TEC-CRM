package database;

import enums.MetodoPago;
import enums.TipoComprobante;
import interfaces.IRepositorio;
import modelo.Boleta;
import modelo.Comprobante;
import modelo.Factura;
import modelo.OrdenServicio;
import java.sql.*;
import java.util.ArrayList;

public class ComprobanteDAO implements IRepositorio<Comprobante> {
    private final OrdenServicioDAO ordenDAO = new OrdenServicioDAO();

    @Override
    public boolean insertar(Comprobante c) {
        String sql = "INSERT INTO Comprobantes (numero_serie, tipo_comprobante, fecha_emision, orden_codigo, metodo_pago, subtotal_base, descuento, subtotal_neto, igv, total, doc_receptor, razon_social, direccion_fiscal) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNumeroSerie());
            ps.setString(2, c.obtenerTipoComprobante().name());
            ps.setString(3, c.getFechaEmision());
            ps.setString(4, (c.getOrden() != null) ? c.getOrden().getCodigo() : null);
            ps.setString(5, c.getMetodoPago().name());
            ps.setDouble(6, c.getSubtotalBase());
            ps.setDouble(7, c.getDescuentoAplicado());
            ps.setDouble(8, c.getSubtotalNeto());
            ps.setDouble(9, c.getIgv());
            ps.setDouble(10, c.getTotal());

            if (c instanceof Boleta bol) {
                ps.setString(11, bol.getDniCliente());
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.VARCHAR);
            } else if (c instanceof Factura fac) {
                ps.setString(11, fac.getRucEmpresa());
                ps.setString(12, fac.getRazonSocial());
                ps.setString(13, fac.getDireccionFiscal());
            } else {
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.VARCHAR);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR ComprobanteDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public Comprobante buscarPorId(String numeroSerie) {
        String sql = "SELECT * FROM Comprobantes WHERE numero_serie = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numeroSerie);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearComprobante(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR ComprobanteDAO.buscarPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public ArrayList<Comprobante> listarTodos() {
        ArrayList<Comprobante> lista = new ArrayList<>();
        String sql = "SELECT * FROM Comprobantes ORDER BY fecha_emision DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearComprobante(rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR ComprobanteDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Comprobante c) {
        // Los comprobantes fiscales son inmutables por normativa contable
        return false;
    }

    @Override
    public boolean eliminar(String numeroSerie) {
        String sql = "DELETE FROM Comprobantes WHERE numero_serie=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, numeroSerie);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR ComprobanteDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    private Comprobante mapearComprobante(ResultSet rs) throws SQLException {
        String tipoStr = rs.getString("tipo_comprobante");
        String ordenCod = rs.getString("orden_codigo");
        OrdenServicio ord = (ordenCod != null) ? ordenDAO.buscarPorId(ordenCod) : null;

        MetodoPago metodo = MetodoPago.EFECTIVO;
        try { metodo = MetodoPago.valueOf(rs.getString("metodo_pago")); } catch (Exception ignored) {}

        if ("FACTURA".equalsIgnoreCase(tipoStr)) {
            return new Factura(
                    rs.getString("numero_serie"),
                    rs.getString("fecha_emision"),
                    ord, metodo,
                    rs.getDouble("subtotal_base"),
                    rs.getDouble("descuento"),
                    rs.getDouble("subtotal_neto"),
                    rs.getDouble("igv"),
                    rs.getDouble("total"),
                    rs.getString("doc_receptor"),
                    rs.getString("razon_social"),
                    rs.getString("direccion_fiscal")
            );
        } else {
            return new Boleta(
                    rs.getString("numero_serie"),
                    rs.getString("fecha_emision"),
                    ord, metodo,
                    rs.getDouble("subtotal_base"),
                    rs.getDouble("descuento"),
                    rs.getDouble("subtotal_neto"),
                    rs.getDouble("igv"),
                    rs.getDouble("total"),
                    rs.getString("doc_receptor")
            );
        }
    }
}
