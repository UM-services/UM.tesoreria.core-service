package um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorPagina;

public interface GetPaginatedProveedoresUseCase {
    ProveedorPagina getPaginatedProveedores(int page, int size);
}
