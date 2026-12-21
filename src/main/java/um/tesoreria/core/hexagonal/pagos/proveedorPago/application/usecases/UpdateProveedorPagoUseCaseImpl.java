package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.UpdateProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;

@Component
@RequiredArgsConstructor
public class UpdateProveedorPagoUseCaseImpl implements UpdateProveedorPagoUseCase {

    private final ProveedorPagoRepository proveedorPagoRepository;

    @Override
    public ProveedorPago updateProveedorPago(Long proveedorPagoId, ProveedorPago proveedorPago) {
        ProveedorPago actualizado = new ProveedorPago(
                proveedorPagoId,
                proveedorPago.proveedorMovimientoIdPago(),
                proveedorPago.proveedorMovimientoIdFactura(),
                proveedorPago.importeAplicado(),
                proveedorPago.fechaPago(),
                proveedorPago.trazaContable());
        return proveedorPagoRepository.save(actualizado);
    }
}
