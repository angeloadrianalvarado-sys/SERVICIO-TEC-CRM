package database;

import enums.EstadoOrden;
import interfaces.IRepositorio;
import modelo.*;
import java.sql.*;
import java.util.ArrayList;

public class OrdenServicioDAO implements IRepositorio<OrdenServicio> {
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final TecnicoDAO tecnicoDAO = new TecnicoDAO();
    private final DispositivoDAO dispositivoDAO = new DispositivoDAO();
    private final RepuestoDAO repuestoDAO = new RepuestoDAO();

    @Override
    public boolean insertar(OrdenServicio o) {
        String sql = "INSERT INTO Ordenes (codigo, fecha_ingreso, tipo_servicio, falla_reportada, diagnostico, costo_mano_obra, estado, cliente_id, tecnico_id, dispositivo_codigo) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getCodigo());
            ps.setString(2, o.getFechaIngreso());
            ps.setString(3, o.getTipoServicio());
            ps.setString(4, o.getFallaReportada());
            ps.setString(5, o.getDiagnosticoTecnico());
            ps.setDouble(6, o.getCostoManoObra());
            ps.setString(7, o.getEstadoActual().name());
            ps.setString(8, (o.getCliente() != null) ? o.getCliente().getId() : null);
            ps.setString(9, (o.getTecnico() != null) ? o.getTecnico().getId() : null);
            ps.setString(10, (o.getDispositivo() != null) ? o.getDispositivo().getCodigo() : null);

            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                guardarDetallesYHistorial(con, o);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("  [ERROR OrdenServicioDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public OrdenServicio buscarPorId(String codigo) {
        String sql = "SELECT * FROM Ordenes WHERE codigo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(con, rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR OrdenServicioDAO.buscarPorId] " + e.getMessage());
        }
        return null;
    }

    @Override
    public ArrayList<OrdenServicio> listarTodos() {
        ArrayList<OrdenServicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM Ordenes ORDER BY fecha_ingreso DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearOrden(con, rs));
            }
        } catch (SQLException e) {
            System.err.println("  [ERROR OrdenServicioDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(OrdenServicio o) {
        String sql = "UPDATE Ordenes SET falla_reportada=?, diagnostico=?, costo_mano_obra=?, estado=?, tecnico_id=? WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getFallaReportada());
            ps.setString(2, o.getDiagnosticoTecnico());
            ps.setDouble(3, o.getCostoManoObra());
            ps.setString(4, o.getEstadoActual().name());
            ps.setString(5, (o.getTecnico() != null) ? o.getTecnico().getId() : null);
            ps.setString(6, o.getCodigo());

            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                guardarDetallesYHistorial(con, o);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("  [ERROR OrdenServicioDAO.actualizar] " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM Ordenes WHERE codigo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("  [ERROR OrdenServicioDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    private void guardarDetallesYHistorial(Connection con, OrdenServicio o) {
        // Guardar detalles de repuestos
        String sqlDet = "IF NOT EXISTS (SELECT * FROM DetallesOrden WHERE id = ?) " +
                        "INSERT INTO DetallesOrden (id, orden_codigo, repuesto_codigo, cantidad, precio_aplicado, subtotal) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement psDet = con.prepareStatement(sqlDet)) {
            for (DetalleServicio d : o.getDetalles()) {
                psDet.setString(1, d.getIdDetalle());
                psDet.setString(2, d.getIdDetalle());
                psDet.setString(3, o.getCodigo());
                psDet.setString(4, (d.getRepuesto() != null) ? d.getRepuesto().getCodigo() : null);
                psDet.setInt(5, d.getCantidad());
                psDet.setDouble(6, d.getPrecioAplicado());
                psDet.setDouble(7, d.calcularSubtotal());
                psDet.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("  [AVISO guardarDetalles] " + e.getMessage());
        }

        // Guardar historial
        String sqlHist = "INSERT INTO HistorialOrden (orden_codigo, fecha_hora, estado, responsable, observacion) " +
                         "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement psHist = con.prepareStatement(sqlHist)) {
            for (RegistroHistorial h : o.getHistorial()) {
                psHist.setString(1, o.getCodigo());
                psHist.setString(2, h.getFechaHora());
                psHist.setString(3, h.getEstado().name());
                psHist.setString(4, h.getResponsable());
                psHist.setString(5, h.getObservacion());
                psHist.executeUpdate();
            }
        } catch (SQLException ignored) {}
    }

    private OrdenServicio mapearOrden(Connection con, ResultSet rs) throws SQLException {
        String cliId = rs.getString("cliente_id");
        String tecId = rs.getString("tecnico_id");
        String dispCod = rs.getString("dispositivo_codigo");

        Cliente cli = (cliId != null) ? clienteDAO.buscarPorId(cliId) : null;
        Tecnico tec = (tecId != null) ? tecnicoDAO.buscarPorId(tecId) : null;
        Dispositivo disp = (dispCod != null) ? dispositivoDAO.buscarPorId(dispCod) : null;

        String estadoStr = rs.getString("estado");
        EstadoOrden estado = EstadoOrden.RECIBIDO;
        try {
            estado = EstadoOrden.valueOf(estadoStr);
        } catch (Exception ignored) {}

        OrdenServicio o = new OrdenServicio(
                rs.getString("codigo"),
                rs.getString("fecha_ingreso"),
                rs.getString("tipo_servicio"),
                rs.getString("falla_reportada"),
                rs.getString("diagnostico"),
                rs.getDouble("costo_mano_obra"),
                estado,
                cli, tec, disp
        );

        // Cargar detalles de repuestos
        String sqlDet = "SELECT * FROM DetallesOrden WHERE orden_codigo = ?";
        try (PreparedStatement psDet = con.prepareStatement(sqlDet)) {
            psDet.setString(1, o.getCodigo());
            try (ResultSet rsDet = psDet.executeQuery()) {
                while (rsDet.next()) {
                    String repCod = rsDet.getString("repuesto_codigo");
                    Repuesto rep = (repCod != null) ? repuestoDAO.buscarPorId(repCod) : null;
                    DetalleServicio det = new DetalleServicio(
                            rsDet.getString("id"),
                            rep,
                            rsDet.getInt("cantidad"),
                            rsDet.getDouble("precio_aplicado")
                    );
                    o.agregarDetalleExistente(det);
                }
            }
        } catch (SQLException ignored) {}

        // Cargar historial
        String sqlHist = "SELECT * FROM HistorialOrden WHERE orden_codigo = ? ORDER BY id ASC";
        try (PreparedStatement psHist = con.prepareStatement(sqlHist)) {
            psHist.setString(1, o.getCodigo());
            try (ResultSet rsHist = psHist.executeQuery()) {
                while (rsHist.next()) {
                    EstadoOrden estHist = EstadoOrden.RECIBIDO;
                    try { estHist = EstadoOrden.valueOf(rsHist.getString("estado")); } catch (Exception ignored) {}
                    RegistroHistorial h = new RegistroHistorial(
                            rsHist.getString("fecha_hora"),
                            estHist,
                            rsHist.getString("responsable"),
                            rsHist.getString("observacion")
                    );
                    o.agregarHistorialExistente(h);
                }
            }
        } catch (SQLException ignored) {}

        return o;
    }
}
