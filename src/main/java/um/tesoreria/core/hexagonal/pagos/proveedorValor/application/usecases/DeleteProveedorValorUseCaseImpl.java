package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.DeleteProveedorValorUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteProveedorValorUseCaseImpl implements DeleteProveedorValorUseCase {

    private final ProveedorValorRepository proveedorValorRepository;

    @Override
    public void deleteByProveedorValorId(Long proveedorValorId) {
        proveedorValorRepository.deleteByProveedorValorId(proveedorValorId);
    }

    @Override
    public void deleteAllByProveedorValorIdIn(List<Long> proveedorValorIds) {
        proveedorValorRepository.deleteAllByProveedorValorIdIn(proveedorValorIds);
    }
}
