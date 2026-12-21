package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.DeleteProveedorArticuloUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteProveedorArticuloUseCaseImpl implements DeleteProveedorArticuloUseCase {

    private final ProveedorArticuloRepository proveedorArticuloRepository;

    @Override
    @Transactional
    public void deleteById(Long proveedorArticuloId) {
        proveedorArticuloRepository.deleteById(proveedorArticuloId);
    }

    @Override
    @Transactional
    public void deleteAllByIdIn(List<Long> proveedorArticuloIds) {
        if (proveedorArticuloIds == null || proveedorArticuloIds.isEmpty()) {
            return;
        }
        proveedorArticuloRepository.deleteAllByIdIn(proveedorArticuloIds);
    }
}
