package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;

public interface UpdateProveedorPagoUseCase {

    ProveedorPago updateProveedorPago(Long proveedorPagoId, ProveedorPago proveedorPago);
}
