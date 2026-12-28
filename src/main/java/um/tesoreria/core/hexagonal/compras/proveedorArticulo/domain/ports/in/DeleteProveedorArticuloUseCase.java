package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in;

import java.util.List;

public interface DeleteProveedorArticuloUseCase {

    void deleteById(Long proveedorArticuloId);

    void deleteAllByIdIn(List<Long> proveedorArticuloIds);
}
