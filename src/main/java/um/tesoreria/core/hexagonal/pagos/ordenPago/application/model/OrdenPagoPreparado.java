package um.tesoreria.core.hexagonal.pagos.ordenPago.application.model;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoComprobante;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoContexto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEjercicio;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFactura;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoProveedor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Orden de pago resuelta contra la base: datos del comprobante, facturas a cancelar,
 * contexto del motor de asientos y errores de validación detectados al armarla.
 */
public record OrdenPagoPreparado(OrdenPagoProveedor proveedor, OrdenPagoComprobante comprobante,
                                 OrdenPagoEjercicio ejercicio, List<OrdenPagoMovimiento> facturas,
                                 List<OrdenPagoFactura> facturasSolicitud, OrdenPagoContexto contexto,
                                 BigDecimal totalFacturas, BigDecimal totalValores, Integer prefijo,
                                 Long numeroComprobante, List<String> errores) {
}
