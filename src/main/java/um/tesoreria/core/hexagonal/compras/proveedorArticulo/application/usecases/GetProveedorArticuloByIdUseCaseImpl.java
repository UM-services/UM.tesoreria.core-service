package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.exception.ProveedorArticuloException;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.GetProveedorArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloRepository;

@Component
@RequiredArgsConstructor
public class GetProveedorArticuloByIdUseCaseImpl implements GetProveedorArticuloByIdUseCase {

    private final ProveedorArticuloRepository proveedorArticuloRepository;

    @Override
    public ProveedorArticulo getById(Long proveedorArticuloId) {
        return proveedorArticuloRepository.findById(proveedorArticuloId)
                .orElseThrow(() -> new ProveedorArticuloException(proveedorArticuloId));
    }
}
