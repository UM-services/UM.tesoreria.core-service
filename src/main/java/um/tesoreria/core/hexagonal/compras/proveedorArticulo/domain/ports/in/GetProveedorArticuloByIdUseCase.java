package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;

public interface GetProveedorArticuloByIdUseCase {

    ProveedorArticulo getById(Long proveedorArticuloId);
}
