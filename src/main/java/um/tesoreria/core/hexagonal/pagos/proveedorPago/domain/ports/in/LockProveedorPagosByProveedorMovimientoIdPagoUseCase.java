package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;

import java.util.List;

public interface LockProveedorPagosByProveedorMovimientoIdPagoUseCase {
    /** Bloquea para escritura las aplicaciones de la orden, por factura ascendente, y devuelve su estado vigente. */
    List<ProveedorPago> lockProveedorPagos(Long proveedorMovimientoIdPago);
}
