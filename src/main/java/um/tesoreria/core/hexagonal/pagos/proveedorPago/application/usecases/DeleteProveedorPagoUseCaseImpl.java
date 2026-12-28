package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.DeleteProveedorPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteProveedorPagoUseCaseImpl implements DeleteProveedorPagoUseCase {

    private final ProveedorPagoRepository proveedorPagoRepository;

    @Override
    public void deleteByProveedorPagoId(Long proveedorPagoId) {
        proveedorPagoRepository.deleteByProveedorPagoId(proveedorPagoId);
    }

    @Override
    public void deleteAllByProveedorPagoIdIn(List<Long> proveedorPagoIds) {
        proveedorPagoRepository.deleteAllByProveedorPagoIdIn(proveedorPagoIds);
    }
}
