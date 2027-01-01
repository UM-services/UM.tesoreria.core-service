package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValorIdsByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorValorIdsByProveedorMovimientoIdUseCaseImpl
        implements GetProveedorValorIdsByProveedorMovimientoIdUseCase {

    private final ProveedorValorRepository proveedorValorRepository;

    @Override
    public List<Long> getProveedorValorIds(Long proveedorMovimientoId) {
        List<Long> ids = new ArrayList<>();
        for (var proveedorValor : proveedorValorRepository.findAllByProveedorMovimientoId(proveedorMovimientoId)) {
            if (proveedorValor != null && proveedorValor.valorMovimientoId() != null) {
                ids.add(proveedorValor.valorMovimientoId());
            }
        }
        return ids;
    }
}
