package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.FindProveedorMovimientoByComprobanteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindProveedorMovimientoByComprobanteUseCaseImpl
        implements FindProveedorMovimientoByComprobanteUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    public Optional<ProveedorMovimiento> findByComprobante(Integer proveedorId, Integer comprobanteId,
                                                           Integer prefijo, Long numeroComprobante) {
        return repository.findByProveedorIdAndComprobanteIdAndPrefijoAndNumeroComprobante(
                proveedorId, comprobanteId, prefijo, numeroComprobante);
    }
}
