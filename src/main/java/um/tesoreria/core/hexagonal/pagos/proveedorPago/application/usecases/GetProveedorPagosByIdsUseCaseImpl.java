package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorPagosByIdsUseCaseImpl implements GetProveedorPagosByIdsUseCase {

    private final ProveedorPagoRepository proveedorPagoRepository;

    @Override
    public List<ProveedorPago> getProveedorPagosByIds(List<Long> proveedorPagoIds) {
        if (proveedorPagoIds == null || proveedorPagoIds.isEmpty()) {
            return List.of();
        }
        return proveedorPagoRepository.findAllByIdIn(proveedorPagoIds);
    }
}
