package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.AnulacionComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoDetalle;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoResumen;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ValorAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoDetalleUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.CostosAsignadosRepository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoPagosGateway;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Detalle de un comprobante de proveedor: pagos aplicados cuando es una factura,
 * valores cuando es una orden de pago, y el estado de anulación resuelto en el
 * backend (el front sólo traduce los motivos).
 */
@Component
@RequiredArgsConstructor
public class GetProveedorMovimientoDetalleUseCaseImpl implements GetProveedorMovimientoDetalleUseCase {

    private final ProveedorMovimientoRepository repository;
    private final ProveedorMovimientoPagosGateway pagosGateway;
    private final CostosAsignadosRepository costosAsignadosRepository;

    @Override
    public ProveedorMovimientoDetalle getProveedorMovimientoDetalle(Long proveedorMovimientoId) {
        ProveedorMovimiento movimiento = repository.findById(proveedorMovimientoId)
                .orElseThrow(() -> new ProveedorMovimientoException(proveedorMovimientoId));

        boolean esOrdenPago = ComprobanteFormato.esOrdenPago(movimiento);

        List<PagoAplicado> pagos = esOrdenPago
                ? List.of()
                : proveedorPagosDeFactura(proveedorMovimientoId);

        List<ValorAplicado> valores = esOrdenPago
                ? valoresDeOrdenPago(proveedorMovimientoId)
                : List.of();

        boolean tieneCostos = costosAsignadosRepository.existsByProveedorMovimientoId(proveedorMovimientoId);

        return ProveedorMovimientoDetalle.builder()
                .proveedorMovimientoId(proveedorMovimientoId)
                .tipo(esOrdenPago
                        ? ProveedorMovimientoDetalle.TIPO_ORDEN_PAGO
                        : ProveedorMovimientoDetalle.TIPO_FACTURA)
                .cabecera(toResumen(movimiento, tieneCostos))
                .pagos(pagos)
                .valores(valores)
                .anulacion(toAnulacion(movimiento, tieneCostos, esOrdenPago))
                .build();
    }

    private List<PagoAplicado> proveedorPagosDeFactura(Long proveedorMovimientoId) {
        return pagosGateway.findPagosByFactura(proveedorMovimientoId).stream()
                .map(pago -> {
                    ProveedorMovimiento orden = pago.getProveedorMovimientoIdPago() == null ? null
                            : repository.findById(pago.getProveedorMovimientoIdPago()).orElse(null);
                    PagoAplicado.OrdenPagoResumen resumen = orden == null ? null
                            : new PagoAplicado.OrdenPagoResumen(
                                    orden.getProveedorMovimientoId(),
                                    orden.getProveedorId(),
                                    orden.getNombreBeneficiario(),
                                    orden.getComprobanteId(),
                                    orden.getComprobante() != null ? orden.getComprobante().getDescripcion() : "",
                                    orden.getFechaComprobante(),
                                    orden.getPrefijo(),
                                    orden.getNumeroComprobante(),
                                    orden.getImporte(),
                                    orden.getCancelado(),
                                    orden.getFechaAnulacion());
                    return PagoAplicado.builder()
                            .proveedorPagoId(pago.getProveedorPagoId())
                            .proveedorMovimientoIdPago(pago.getProveedorMovimientoIdPago())
                            .proveedorMovimientoIdFactura(pago.getProveedorMovimientoIdFactura())
                            .importeAplicado(pago.getImporteAplicado())
                            .fechaPago(pago.getFechaPago())
                            .trazaContable(pago.getTrazaContable())
                            .created(pago.getCreated())
                            .updated(pago.getUpdated())
                            .ordenPago(resumen)
                            .build();
                })
                .toList();
    }

    private List<ValorAplicado> valoresDeOrdenPago(Long proveedorMovimientoId) {
        return pagosGateway.findValoresByProveedorMovimientoId(proveedorMovimientoId);
    }

    private ProveedorMovimientoResumen toResumen(ProveedorMovimiento movimiento, boolean tieneCostos) {
        BigDecimal importe = ComprobanteFormato.valor(movimiento.getImporte());
        BigDecimal cancelado = ComprobanteFormato.valor(movimiento.getCancelado());
        List<String> motivos = motivos(movimiento, tieneCostos);

        return ProveedorMovimientoResumen.builder()
                .proveedorMovimientoId(movimiento.getProveedorMovimientoId())
                .comprobanteId(movimiento.getComprobanteId())
                .comprobanteDescripcion(ComprobanteFormato.descripcion(movimiento))
                .ordenPago(ComprobanteFormato.ordenPago(movimiento))
                .numero(ComprobanteFormato.numero(movimiento))
                .fechaComprobante(movimiento.getFechaComprobante())
                .importe(importe)
                .cancelado(cancelado)
                .saldo(importe.subtract(cancelado))
                .fechaAnulacion(movimiento.getFechaAnulacion())
                .anulable(motivos.isEmpty())
                .motivosNoAnulable(motivos)
                .requierePrivilegioOp(ComprobanteFormato.esOrdenPago(movimiento))
                .build();
    }

    private AnulacionComprobante toAnulacion(ProveedorMovimiento movimiento, boolean tieneCostos,
                                             boolean esOrdenPago) {
        List<String> motivos = motivos(movimiento, tieneCostos);
        return AnulacionComprobante.builder()
                .habilitada(motivos.isEmpty())
                .motivos(motivos)
                .requierePrivilegioOp(esOrdenPago)
                .build();
    }

    private List<String> motivos(ProveedorMovimiento movimiento, boolean tieneCostos) {
        List<String> motivos = new ArrayList<>();
        if (movimiento.getFechaAnulacion() != null) {
            motivos.add(AnulacionComprobante.YA_ANULADA);
        }
        if (tieneCostos) {
            motivos.add(AnulacionComprobante.COSTOS_ASIGNADOS);
        }
        return motivos;
    }
}
