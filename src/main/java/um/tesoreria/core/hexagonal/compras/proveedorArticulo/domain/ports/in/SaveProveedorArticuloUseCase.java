package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;

public interface SaveProveedorArticuloUseCase {

    ProveedorArticulo save(ProveedorArticulo proveedorArticulo);
}
