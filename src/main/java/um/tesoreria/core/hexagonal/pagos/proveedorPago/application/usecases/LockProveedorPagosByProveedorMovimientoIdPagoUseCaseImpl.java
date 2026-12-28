package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.LockProveedorPagosByProveedorMovimientoIdPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LockProveedorPagosByProveedorMovimientoIdPagoUseCaseImpl
        implements LockProveedorPagosByProveedorMovimientoIdPagoUseCase {

    private final ProveedorPagoRepository proveedorPagoRepository;

    @Override
    public List<ProveedorPago> lockProveedorPagos(Long proveedorMovimientoIdPago) {
        return proveedorPagoRepository.lockAllByProveedorMovimientoIdPago(proveedorMovimientoIdPago);
    }
}
