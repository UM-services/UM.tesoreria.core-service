package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class GetProveedorMovimientoIdsByProveedorArticuloIdsUseCaseImpl
        implements GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase {

    private final ProveedorArticuloRepository repository;

    @Override
    public Map<Long, Long> getProveedorMovimientoIdsByProveedorArticuloIds(Collection<Long> proveedorArticuloIds) {
        if (proveedorArticuloIds == null || proveedorArticuloIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> result = new HashMap<>();
        repository.findAllByProveedorArticuloIdIn(proveedorArticuloIds)
                .forEach(item -> result.put(item.getProveedorArticuloId(), item.getProveedorMovimientoId()));
        return result;
    }

}
