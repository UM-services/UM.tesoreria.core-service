package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface UpdateProveedorMovimientoCanceladoUseCase {

    void updateCancelado(Long proveedorMovimientoId, BigDecimal cancelado);

    void updateFechaAnulacion(Long proveedorMovimientoId, OffsetDateTime fechaAnulacion);

    void updateAsiento(Long proveedorMovimientoId, OffsetDateTime fechaContable, Integer ordenContable);
}
