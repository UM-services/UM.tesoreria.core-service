package um.tesoreria.core.hexagonal.compras.proveedor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorPagina;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetPaginatedProveedoresUseCase;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.out.ProveedorRepository;

@Component
@RequiredArgsConstructor
public class GetPaginatedProveedoresUseCaseImpl implements GetPaginatedProveedoresUseCase {
    private final ProveedorRepository repository;

    @Override
    public ProveedorPagina getPaginatedProveedores(int page, int size) {
        return repository.findAllPaginated(page, size);
    }
}
