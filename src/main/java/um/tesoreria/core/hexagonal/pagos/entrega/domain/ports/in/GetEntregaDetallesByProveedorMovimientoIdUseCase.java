package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaDetalle;

import java.util.List;
import java.util.Optional;

public interface GetEntregaDetallesByProveedorMovimientoIdUseCase {
    List<EntregaDetalle> getEntregaDetallesByProveedorMovimientoId(Long proveedorMovimientoId);

    List<EntregaDetalle> getEntregaDetallesByProveedorMovimientoIds(List<Long> proveedorMovimientoIds);

    List<EntregaDetalle> getEntregaDetallesByEntregaId(Long entregaId);

    List<EntregaDetalle> getEntregaDetallesByProveedorMovimientoIdAndOrden(Long proveedorMovimientoId, Integer orden);

    List<EntregaDetalle> getEntregaDetallesByProveedorArticuloId(Long proveedorArticuloId);

    Optional<EntregaDetalle> getEntregaDetalleById(Long entregaDetalleId);
}
