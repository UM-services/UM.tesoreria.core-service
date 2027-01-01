package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface EntregaDetalleRepository {
    List<EntregaDetalle> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds);

    List<EntregaDetalle> findAllByProveedorMovimientoIdOrderByOrden(Long proveedorMovimientoId);

    List<EntregaDetalle> findAllByProveedorMovimientoIdInOrderByOrden(List<Long> proveedorMovimientoIds);

    List<EntregaDetalle> findAllByEntregaIdOrderByOrden(Long entregaId);

    List<EntregaDetalle> findAllByProveedorMovimientoIdAndOrden(Long proveedorMovimientoId, Integer orden);

    List<EntregaDetalle> findAllByProveedorArticuloId(Long proveedorArticuloId);

    List<EntregaAjusteCosto> findAjusteCostoByFechaContableGreaterThanEqual(OffsetDateTime fechaContableDesde);

    Optional<EntregaDetalle> findById(Long entregaDetalleId);

    EntregaDetalle save(EntregaDetalle entregaDetalle);

    void deleteByEntregaDetalleId(Long entregaDetalleId);
}
