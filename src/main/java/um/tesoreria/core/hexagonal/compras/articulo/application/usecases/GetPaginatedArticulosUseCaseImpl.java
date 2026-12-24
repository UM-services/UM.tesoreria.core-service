package um.tesoreria.core.hexagonal.compras.articulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.PaginaArticulos;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetPaginatedArticulosUseCase;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloRepository;

@Component
@RequiredArgsConstructor
public class GetPaginatedArticulosUseCaseImpl implements GetPaginatedArticulosUseCase {
    private final ArticuloRepository repository;

    @Override
    public PaginaArticulos getPaginatedArticulosByTipo(String tipo, int page, int size) {
        return repository.findAllPaginatedByTipo(tipo, page, size);
    }
}
