package um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.articulo.domain.model.Articulo;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.PaginaArticulos;

public interface GetPaginatedArticulosUseCase {
    PaginaArticulos getPaginatedArticulosByTipo(String tipo, int page, int size);
}
