package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorComprobante;

import java.util.List;

public interface ProveedorComprobanteRepository {
    List<ProveedorComprobante> findAllByProveedorMovimientoIdOrdenPago(Long proveedorMovimientoId);
}
