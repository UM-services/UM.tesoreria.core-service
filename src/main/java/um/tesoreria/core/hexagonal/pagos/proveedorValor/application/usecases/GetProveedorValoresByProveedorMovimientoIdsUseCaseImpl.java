package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorValoresByProveedorMovimientoIdsUseCaseImpl
        implements GetProveedorValoresByProveedorMovimientoIdsUseCase {

    private final ProveedorValorRepository proveedorValorRepository;

    @Override
    public List<ProveedorValorReferencia> getProveedorValores(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) {
            return List.of();
        }
        return proveedorValorRepository.findAllByProveedorMovimientoIdIn(proveedorMovimientoIds);
    }
}
