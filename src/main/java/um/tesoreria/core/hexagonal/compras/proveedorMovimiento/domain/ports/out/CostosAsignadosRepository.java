package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import java.util.List;
import java.util.Set;

public interface CostosAsignadosRepository {
    Set<Long> findProveedorMovimientoIdsWithCostos(List<Long> proveedorMovimientoIds);
    boolean existsByProveedorMovimientoId(Long proveedorMovimientoId);
}
