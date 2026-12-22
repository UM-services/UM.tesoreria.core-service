package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.LockProveedorMovimientosByIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LockProveedorMovimientosByIdsUseCaseImpl implements LockProveedorMovimientosByIdsUseCase {
    private final ProveedorMovimientoRepository repository;

    @Override
    public List<ProveedorMovimiento> lockProveedorMovimientosByIds(List<Long> proveedorMovimientoIds) {
        List<Long> ordenados = proveedorMovimientoIds.stream().distinct().sorted().toList();
        return ordenados.isEmpty() ? List.of() : repository.lockAllByIds(ordenados);
    }
}
