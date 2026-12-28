package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.EntregaAsiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoEntregaGateway;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class CuentaMovimientoEntregaGatewayAdapter implements CuentaMovimientoEntregaGateway {

    private final GetEntregaDetallesByProveedorMovimientoIdUseCase getEntregaDetalles;
    private final GetEntregaByIdUseCase getEntregaById;

    @Override
    public List<EntregaAsiento> findAllDetalleByProveedorMovimientoId(Long proveedorMovimientoId,
                                                                       Boolean soloActivas) {
        List<Long> entregaIds = getEntregaDetalles.getEntregaDetallesByProveedorMovimientoId(proveedorMovimientoId)
                .stream()
                .map(detalle -> detalle.entregaId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return entregas(entregaIds, soloActivas);
    }

    @Override
    public List<EntregaAsiento> findAllDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds,
                                                                        Boolean soloActivas) {
        List<Long> entregaIds = getEntregaDetalles.getEntregaDetallesByProveedorMovimientoIds(proveedorMovimientoIds)
                .stream()
                .map(detalle -> detalle.entregaId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return entregas(entregaIds, soloActivas);
    }

    private List<EntregaAsiento> entregas(List<Long> entregaIds, Boolean soloActivas) {
        List<EntregaAsiento> entregas = new ArrayList<>();
        for (Long entregaId : entregaIds) {
            getEntregaById.getEntregaById(entregaId).ifPresent(entrega -> {
                if (Boolean.TRUE.equals(soloActivas) && !Byte.valueOf((byte) 0).equals(entrega.getAnulada())) {
                    return;
                }
                entregas.add(new EntregaAsiento(entrega.getFechaContable(), entrega.getOrdenContable()));
            });
        }
        entregas.sort(Comparator
                .comparing(EntregaAsiento::fechaContable,
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(EntregaAsiento::ordenContable,
                        Comparator.nullsFirst(Comparator.naturalOrder())));
        return entregas;
    }
}
