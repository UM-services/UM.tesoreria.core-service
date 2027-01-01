package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValorIdsByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ProveedorValorIdsPort;

import java.util.List;

/** Cruce con pagos/proveedorValor por su puerto público: sólo ids. */
@Component
@RequiredArgsConstructor
public class ProveedorValorIdsAdapter implements ProveedorValorIdsPort {

    private final GetProveedorValorIdsByProveedorMovimientoIdUseCase getProveedorValorIds;

    @Override
    public List<Long> findValorMovimientoIdsByProveedorMovimientoId(Long proveedorMovimientoId) {
        return getProveedorValorIds.getProveedorValorIds(proveedorMovimientoId);
    }
}
