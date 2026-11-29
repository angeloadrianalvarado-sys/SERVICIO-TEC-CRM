package modelo;

import enums.MetodoPago;
import enums.TipoComprobante;

public class Factura extends Comprobante {
    private String rucEmpresa;
    private String razonSocial;
    private String direccionFiscal;

    public Factura(String numeroSerie, OrdenServicio orden, MetodoPago metodoPago, String rucEmpresa, String razonSocial, String direccionFiscal) {
        super(numeroSerie, orden, metodoPago);
        this.rucEmpresa = (rucEmpresa != null) ? rucEmpresa.trim() : "20000000001";
        this.razonSocial = (razonSocial != null) ? razonSocial.trim() : "EMPRESA S.A.C.";
        this.direccionFiscal = (direccionFiscal != null) ? direccionFiscal.trim() : "Lima, Perú";
    }

    public Factura(String numeroSerie, String fechaEmision, OrdenServicio orden, MetodoPago metodoPago,
                   double subtotalBase, double descuentoAplicado, double subtotalNeto, double igv, double total,
                   String rucEmpresa, String razonSocial, String direccionFiscal) {
        super(numeroSerie, fechaEmision, orden, metodoPago, subtotalBase, descuentoAplicado, subtotalNeto, igv, total);
        this.rucEmpresa = rucEmpresa;
        this.razonSocial = razonSocial;
        this.direccionFiscal = direccionFiscal;
    }

    @Override
    public TipoComprobante obtenerTipoComprobante() {
        return TipoComprobante.FACTURA;
    }

    @Override
    public String generarDetalleImpreso() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("                  FACTURA ELECTRÓNICA DE VENTA                          \n");
        sb.append("                       SERVICIO-TEC CRM                                 \n");
        sb.append("                    RUC EMISOR: 20601234567                             \n");
        sb.append("========================================================================\n");
        sb.append(String.format(" SERIE-NUMERO      : %s\n", numeroSerie));
        sb.append(String.format(" FECHA DE EMISIÓN  : %s\n", fechaEmision));
        sb.append(String.format(" RAZÓN SOCIAL      : %s\n", razonSocial));
        sb.append(String.format(" RUC RECEPTOR      : %s\n", rucEmpresa));
        sb.append(String.format(" DIRECCIÓN FISCAL  : %s\n", direccionFiscal));
        sb.append(String.format(" FORMA DE PAGO     : %s\n", metodoPago.getNombre()));
        sb.append("------------------------------------------------------------------------\n");
        if (orden != null) {
            sb.append(String.format(" SERVICIO TÉCNICO  : Orden %s - %s\n", orden.getCodigo(), orden.getTipoServicio()));
            sb.append(String.format(" DISPOSITIVO       : %s\n", orden.getDispositivo().toString()));
            sb.append(String.format(" MANO DE OBRA      : S/ %8.2f\n", orden.getCostoManoObra()));
            sb.append(" REPUESTOS UTILIZADOS:\n");
            orden.getDetalles().forEach(d -> sb.append("   ").append(d.toString()).append("\n"));
        }
        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format(" OP. GRAVADA (NETO): S/ %8.2f\n", subtotalNeto));
        sb.append(String.format(" DESCUENTO APLICADO: -S/ %7.2f\n", descuentoAplicado));
        sb.append(String.format(" I.G.V. (18%%)      : S/ %8.2f\n", igv));
        sb.append(String.format(" TOTAL FACTURADO   : S/ %8.2f\n", total));
        sb.append("========================================================================\n");
        sb.append(" Representación impresa autorizada para fines contables y tributarios.\n");
        sb.append("========================================================================\n");
        return sb.toString();
    }

    public String getRucEmpresa() { return rucEmpresa; }
    public String getRazonSocial() { return razonSocial; }
    public String getDireccionFiscal() { return direccionFiscal; }
}
