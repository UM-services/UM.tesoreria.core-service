package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CreateProveedorPagoUseCase {

    ProveedorPago createProveedorPago(ProveedorPago proveedorPago);

    ProveedorPago createProveedorPago(Long proveedorMovimientoIdPago, Long proveedorMovimientoIdFactura,
                                      BigDecimal importeAplicado, OffsetDateTime fechaPago, Byte trazaContable);
}
