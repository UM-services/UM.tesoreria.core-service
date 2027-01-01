package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in;

import java.util.Collection;
import java.util.Map;

public interface GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase {

    Map<Long, Long> getProveedorMovimientoIdsByProveedorArticuloIds(Collection<Long> proveedorArticuloIds);

}
