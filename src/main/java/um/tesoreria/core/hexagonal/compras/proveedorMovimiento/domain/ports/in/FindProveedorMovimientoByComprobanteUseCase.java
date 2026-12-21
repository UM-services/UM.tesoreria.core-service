package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;

import java.util.Optional;

public interface FindProveedorMovimientoByComprobanteUseCase {
    Optional<ProveedorMovimiento> findByComprobante(Integer proveedorId, Integer comprobanteId,
                                                     Integer prefijo, Long numeroComprobante);
}
