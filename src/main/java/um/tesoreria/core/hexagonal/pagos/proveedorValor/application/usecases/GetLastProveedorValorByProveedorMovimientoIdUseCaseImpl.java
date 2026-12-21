package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetLastProveedorValorByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetLastProveedorValorByProveedorMovimientoIdUseCaseImpl
        implements GetLastProveedorValorByProveedorMovimientoIdUseCase {

    private final ProveedorValorRepository proveedorValorRepository;

    @Override
    public Optional<ProveedorValor> getLastProveedorValorByProveedorMovimientoId(Long proveedorMovimientoId) {
        return proveedorValorRepository.findFirstByProveedorMovimientoIdOrderByOrdenDesc(proveedorMovimientoId);
    }
}
