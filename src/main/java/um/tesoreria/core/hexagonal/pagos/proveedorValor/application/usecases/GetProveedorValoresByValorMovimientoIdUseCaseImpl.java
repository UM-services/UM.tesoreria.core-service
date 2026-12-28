package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetProveedorValoresByValorMovimientoIdUseCaseImpl
        implements GetProveedorValoresByValorMovimientoIdUseCase {

    private final ProveedorValorRepository proveedorValorRepository;

    @Override
    public List<ProveedorValor> getProveedorValoresByValorMovimientoId(Long valorMovimientoId) {
        return proveedorValorRepository.findAllByValorMovimientoId(valorMovimientoId);
    }
}
