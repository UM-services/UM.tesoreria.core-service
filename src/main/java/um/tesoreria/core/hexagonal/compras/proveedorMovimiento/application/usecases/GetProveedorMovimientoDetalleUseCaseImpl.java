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
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Detalle de un comprobante de proveedor: pagos aplicados cuando es una factura,
 * valores cuando es una orden de pago, y el estado de anulación resuelto en el
 * backend (el front sólo traduce los motivos).
 */
@Component
@RequiredArgsConstructor
public class GetProveedorMovimientoDetalleUseCaseImpl implements GetProveedorMovimientoDetalleUseCase {

    private final ProveedorMovimientoRepository repository;
    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByFactura;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValoresByProveedorMovimientoId;
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdIn;
    private final GetValorByIdUseCase getValorById;
    private final GetBancariaByIdUseCase getBancariaById;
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
        return getProveedorPagosByFactura.getProveedorPagosByFactura(proveedorMovimientoId).stream()
                .map(pago -> {
                    ProveedorMovimiento orden = pago.proveedorMovimientoIdPago() == null ? null
                            : repository.findById(pago.proveedorMovimientoIdPago()).orElse(null);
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
                            .proveedorPagoId(pago.proveedorPagoId())
                            .proveedorMovimientoIdPago(pago.proveedorMovimientoIdPago())
                            .proveedorMovimientoIdFactura(pago.proveedorMovimientoIdFactura())
                            .importeAplicado(pago.importeAplicado())
                            .fechaPago(pago.fechaPago())
                            .trazaContable(pago.trazaContable())
                            .created(pago.created())
                            .updated(pago.updated())
                            .ordenPago(resumen)
                            .build();
                })
                .toList();
    }

    private List<ValorAplicado> valoresDeOrdenPago(Long proveedorMovimientoId) {
        List<Long> ids = getProveedorValoresByProveedorMovimientoId
                .getProveedorValores(proveedorMovimientoId).stream()
                .map(pv -> pv.valorMovimientoId())
                .filter(Objects::nonNull)
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        return getValorMovimientosByIdIn.getValorMovimientos(ids).stream()
                .map(vm -> {
                    String concepto = vm.valorId() == null ? null
                            : getValorById.getValorById(vm.valorId()).map(v -> v.concepto()).orElse(null);
                    String banco = null;
                    String numeroBancaria = null;
                    if (vm.bancariaIdOrigen() != null) {
                        var bancaria = getBancariaById.getBancariaById(vm.bancariaIdOrigen());
                        banco = bancaria.getBanco();
                        numeroBancaria = bancaria.getNumero();
                    }
                    return ValorAplicado.builder()
                            .valorMovimientoId(vm.valorMovimientoId())
                            .valorId(vm.valorId())
                            .fechaEmision(vm.fechaEmision())
                            .numero(vm.numero())
                            .bancariaIdOrigen(vm.bancariaIdOrigen())
                            .fechaEfectivizacion(vm.fechaEfectivizacion())
                            .importe(vm.importe())
                            .estado(vm.estado())
                            .nombreTitular(vm.nombreTitular())
                            .cuitTitular(vm.cuitTitular())
                            .reemplazo(vm.reemplazo())
                            .fechaContable(vm.fechaContable())
                            .ordenContable(vm.ordenContable())
                            .letras(vm.letras())
                            .fechaContableAnulacion(vm.fechaContableAnulacion())
                            .ordenContableAnulacion(vm.ordenContableAnulacion())
                            .concepto(concepto)
                            .banco(banco)
                            .numeroBancaria(numeroBancaria)
                            .build();
                })
                .toList();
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
