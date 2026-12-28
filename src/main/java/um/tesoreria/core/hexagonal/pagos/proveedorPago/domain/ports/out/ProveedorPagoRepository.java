package um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface ProveedorPagoRepository {

    List<ProveedorPago> findAllByProveedorMovimientoIdPago(Long proveedorMovimientoIdPago);

    List<ProveedorPago> findAllByProveedorMovimientoIdFactura(Long proveedorMovimientoIdFactura);

    /** Lectura con bloqueo de escritura, por factura ascendente; debe ser de las primeras lecturas de la transacción. */
    List<ProveedorPago> lockAllByProveedorMovimientoIdPago(Long proveedorMovimientoIdPago);

    List<ProveedorPago> findAllByProveedorMovimientoIdFacturaInAndFechaPagoLessThanEqual(
            Collection<Long> facturaIds, OffsetDateTime fechaHasta);

    List<ProveedorPago> findAllByIdIn(List<Long> proveedorPagoIds);

    ProveedorPago save(ProveedorPago proveedorPago);

    void deleteByProveedorPagoId(Long proveedorPagoId);

    void deleteAllByProveedorPagoIdIn(List<Long> proveedorPagoIds);
}
