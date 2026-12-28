package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.CostosAsignadosRepository;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaDetallesByProveedorMovimientoIdUseCase;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class JpaCostosAsignadosAdapter implements CostosAsignadosRepository {

    private final GetEntregaDetallesByProveedorMovimientoIdUseCase entregaDetallesUseCase;

    @Override
    public Set<Long> findProveedorMovimientoIdsWithCostos(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) {
            return Set.of();
        }
        Set<Long> ids = new HashSet<>();
        var detalles = entregaDetallesUseCase.getEntregaDetallesByProveedorMovimientoIds(proveedorMovimientoIds);
        for (var detalle : detalles) {
            if (detalle.proveedorMovimientoId() != null) {
                ids.add(detalle.proveedorMovimientoId());
            }
        }
        return ids;
    }

    @Override
    public boolean existsByProveedorMovimientoId(Long proveedorMovimientoId) {
        return !entregaDetallesUseCase.getEntregaDetallesByProveedorMovimientoId(proveedorMovimientoId).isEmpty();
    }
}
