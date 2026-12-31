package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;

import java.util.Optional;

public interface GetProveedorMovimientoOrdenPagoByIdUseCase {

    Optional<ProveedorMovimientoOrdenPago> getProveedorMovimientoOrdenPagoById(Long proveedorMovimientoId);
}
