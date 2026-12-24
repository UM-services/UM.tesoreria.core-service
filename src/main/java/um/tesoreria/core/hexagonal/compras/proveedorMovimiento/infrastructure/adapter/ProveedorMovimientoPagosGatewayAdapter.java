package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ValorAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoPagosGateway;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByProveedorMovimientoIdFacturaUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ProveedorMovimientoPagosGatewayAdapter implements ProveedorMovimientoPagosGateway {

    private final GetProveedorPagosByProveedorMovimientoIdFacturaUseCase getProveedorPagosByFactura;
    private final GetProveedorValoresByProveedorMovimientoIdUseCase getProveedorValores;
    private final GetValorMovimientosByIdInUseCase getValorMovimientosByIdIn;
    private final GetValorByIdUseCase getValorById;
    private final GetBancariaByIdUseCase getBancariaById;

    @Override
    public List<PagoAplicado> findPagosByFactura(Long proveedorMovimientoIdFactura) {
        return getProveedorPagosByFactura.getProveedorPagosByFactura(proveedorMovimientoIdFactura).stream()
                .map(pago -> PagoAplicado.builder()
                        .proveedorPagoId(pago.proveedorPagoId())
                        .proveedorMovimientoIdPago(pago.proveedorMovimientoIdPago())
                        .proveedorMovimientoIdFactura(pago.proveedorMovimientoIdFactura())
                        .importeAplicado(pago.importeAplicado())
                        .fechaPago(pago.fechaPago())
                        .trazaContable(pago.trazaContable())
                        .created(pago.created())
                        .updated(pago.updated())
                        .build())
                .toList();
    }

    @Override
    public List<ValorAplicado> findValoresByProveedorMovimientoId(Long proveedorMovimientoId) {
        List<Long> ids = getProveedorValores.getProveedorValores(proveedorMovimientoId).stream()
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

}
