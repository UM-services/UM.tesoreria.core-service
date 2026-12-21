package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorComprobante;

import java.util.List;

public interface GetProveedorComprobantesByOrdenPagoUseCase {
    List<ProveedorComprobante> getProveedorComprobantes(Long proveedorMovimientoId);
}
