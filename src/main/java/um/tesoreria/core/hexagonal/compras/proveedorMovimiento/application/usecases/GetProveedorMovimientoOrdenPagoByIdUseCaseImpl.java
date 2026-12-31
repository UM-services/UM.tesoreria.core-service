package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoOrdenPagoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetProveedorMovimientoOrdenPagoByIdUseCaseImpl
        implements GetProveedorMovimientoOrdenPagoByIdUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    public Optional<ProveedorMovimientoOrdenPago> getProveedorMovimientoOrdenPagoById(
            Long proveedorMovimientoId) {
        return repository.findOrdenPagoById(proveedorMovimientoId);
    }
}
