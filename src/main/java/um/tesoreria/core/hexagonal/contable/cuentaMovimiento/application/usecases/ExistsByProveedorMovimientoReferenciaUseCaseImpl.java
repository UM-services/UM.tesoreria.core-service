package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.ExistsByProveedorMovimientoReferenciaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoRepository;

@Component
@RequiredArgsConstructor
public class ExistsByProveedorMovimientoReferenciaUseCaseImpl implements ExistsByProveedorMovimientoReferenciaUseCase {

    private final CuentaMovimientoRepository cuentaMovimientoRepository;

    @Override
    public boolean existsByProveedorMovimientoReferencia(Long proveedorMovimientoId) {
        return cuentaMovimientoRepository.existsByProveedorMovimientoReferencia(proveedorMovimientoId);
    }
}
