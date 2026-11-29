package modelo;

import enums.MetodoPago;
import enums.TipoComprobante;

public class Boleta extends Comprobante {
    private String dniCliente;

    public Boleta(String numeroSerie, OrdenServicio orden, MetodoPago metodoPago) {
        super(numeroSerie, orden, metodoPago);
        this.dniCliente = (orden != null && orden.getCliente() != null) ? orden.getCliente().getId() : "00000000";
    }

    public Boleta(String numeroSerie, String fechaEmision, OrdenServicio orden, MetodoPago metodoPago,
                  double subtotalBase, double descuentoAplicado, double subtotalNeto, double igv, double total, String dniCliente) {
        super(numeroSerie, fechaEmision, orden, metodoPago, subtotalBase, descuentoAplicado, subtotalNeto, igv, total);
        this.dniCliente = dniCliente;
    }

    @Override
    public TipoComprobante obtenerTipoComprobante() {
        return TipoComprobante.BOLETA;
    }

    @Override
    public String generarDetalleImpreso() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("                   BOLETA DE VENTA ELECTRÓNICA                          \n");
        sb.append("                       SERVICIO-TEC CRM                                 \n");
        sb.append("                    RUC EMISOR: 20601234567                             \n");
        sb.append("========================================================================\n");
        sb.append(String.format(" SERIE-CORRELATIVO : %s\n", numeroSerie));
        sb.append(String.format(" FECHA DE EMISIÓN  : %s\n", fechaEmision));
        sb.append(String.format(" CLIENTE TITULAR   : %s\n", (orden != null && orden.getCliente() != null) ? orden.getCliente().getNombre() : "Cliente General"));
        sb.append(String.format(" DNI TITULAR       : %s\n", dniCliente));
        sb.append(String.format(" MÉTODO DE PAGO    : %s\n", metodoPago.getNombre()));
        sb.append("------------------------------------------------------------------------\n");
        if (orden != null) {
            sb.append(String.format(" ORDEN DE SERVICIO : %s (%s)\n", orden.getCodigo(), orden.getTipoServicio()));
            sb.append(String.format(" DISPOSITIVO       : %s\n", orden.getDispositivo().toString()));
            sb.append(String.format(" MANO DE OBRA      : S/ %8.2f\n", orden.getCostoManoObra()));
            sb.append(" REPUESTOS / PARTES:\n");
            orden.getDetalles().forEach(d -> sb.append("   ").append(d.toString()).append("\n"));
        }
        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format(" MONTO BASE        : S/ %8.2f\n", subtotalBase));
        sb.append(String.format(" DESCUENTO CRM     : -S/ %7.2f\n", descuentoAplicado));
        sb.append(String.format(" SUB-TOTAL NETO    : S/ %8.2f\n", subtotalNeto));
        sb.append(String.format(" I.G.V. (18%%)      : S/ %8.2f\n", igv));
        sb.append(String.format(" TOTAL CANCELADO   : S/ %8.2f\n", total));
        sb.append("========================================================================\n");
        sb.append(" ¡Gracias por su preferencia! Su garantía técnica cubre 90 días calendario.\n");
        sb.append("========================================================================\n");
        return sb.toString();
    }

    public String getDniCliente() { return dniCliente; }
}
