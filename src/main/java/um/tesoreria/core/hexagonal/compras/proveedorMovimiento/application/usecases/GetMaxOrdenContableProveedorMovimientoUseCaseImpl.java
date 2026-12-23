package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetMaxOrdenContableProveedorMovimientoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class GetMaxOrdenContableProveedorMovimientoUseCaseImpl
        implements GetMaxOrdenContableProveedorMovimientoUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    public int maxOrdenContable(OffsetDateTime fechaContable) {
        return repository.findMaxOrdenContableByFecha(fechaContable).orElse(0);
    }
}
