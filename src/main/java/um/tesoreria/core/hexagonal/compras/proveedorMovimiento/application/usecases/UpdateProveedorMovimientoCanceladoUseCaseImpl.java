package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.UpdateProveedorMovimientoCanceladoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class UpdateProveedorMovimientoCanceladoUseCaseImpl
        implements UpdateProveedorMovimientoCanceladoUseCase {

    private final ProveedorMovimientoRepository repository;

    @Override
    public void updateCancelado(Long proveedorMovimientoId, BigDecimal cancelado) {
        ProveedorMovimiento movimiento = repository.findById(proveedorMovimientoId)
                .orElseThrow(() -> new ProveedorMovimientoException(proveedorMovimientoId));
        movimiento.setCancelado(cancelado);
        repository.save(movimiento);
    }

    @Override
    public void updateFechaAnulacion(Long proveedorMovimientoId, java.time.OffsetDateTime fechaAnulacion) {
        ProveedorMovimiento movimiento = repository.findById(proveedorMovimientoId)
                .orElseThrow(() -> new ProveedorMovimientoException(proveedorMovimientoId));
        movimiento.setFechaAnulacion(fechaAnulacion);
        repository.save(movimiento);
    }
}
