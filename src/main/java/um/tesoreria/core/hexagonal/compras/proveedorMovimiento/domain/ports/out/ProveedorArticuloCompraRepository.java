package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorArticuloCompra;

import java.util.List;

public interface ProveedorArticuloCompraRepository {
    List<ProveedorArticuloCompra> findAllByProveedorMovimientoId(Long proveedorMovimientoId, boolean asignables);
    List<ProveedorArticuloCompra> findAllByProveedorMovimientoIds(List<Long> proveedorMovimientoIds, boolean asignables);
}
