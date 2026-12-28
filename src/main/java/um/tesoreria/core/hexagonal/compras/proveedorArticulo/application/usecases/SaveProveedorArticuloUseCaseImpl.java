package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.SaveProveedorArticuloUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;

@Component
@RequiredArgsConstructor
public class SaveProveedorArticuloUseCaseImpl implements SaveProveedorArticuloUseCase {

    private final ProveedorArticuloRepository proveedorArticuloRepository;

    @Override
    @Transactional
    public ProveedorArticulo save(ProveedorArticulo proveedorArticulo) {
        return proveedorArticuloRepository.save(proveedorArticulo);
    }
}
