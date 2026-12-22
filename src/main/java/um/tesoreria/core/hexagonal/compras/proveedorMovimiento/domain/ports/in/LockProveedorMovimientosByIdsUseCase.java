package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;

import java.util.List;

public interface LockProveedorMovimientosByIdsUseCase {
    /** Bloquea para escritura los movimientos, por id ascendente, y devuelve su estado vigente. */
    List<ProveedorMovimiento> lockProveedorMovimientosByIds(List<Long> proveedorMovimientoIds);
}
