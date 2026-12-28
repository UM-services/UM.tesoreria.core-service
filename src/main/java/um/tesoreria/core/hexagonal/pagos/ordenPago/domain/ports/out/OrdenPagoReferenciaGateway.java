package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface OrdenPagoReferenciaGateway {

    Optional<OrdenPagoProveedor> findProveedorById(Integer proveedorId);

    void updateProveedorEmails(Integer proveedorId, String email, String emailInterno);

    OrdenPagoComprobante getComprobanteById(Integer comprobanteId);

    Optional<OrdenPagoEjercicio> findEjercicioByFecha(LocalDate fecha);

    Optional<OrdenPagoTipoValor> findValorById(Integer valorId);

    OrdenPagoTipoValor getValorById(Integer valorId);

    OrdenPagoBancaria getBancariaById(Long bancariaId);

    Optional<OrdenPagoArticulo> findArticuloById(Long articuloId);

    List<OrdenPagoProveedorArticulo> findArticulosByProveedorMovimientoId(Long proveedorMovimientoId);

    Optional<OrdenPagoUbicacionArticulo> findUbicacionArticulo(Integer ubicacionId, Long articuloId);

    List<OrdenPagoEntregaAsignacion> findAsignacionesByProveedorMovimientoIds(List<Long> proveedorMovimientoIds);

    OrdenPagoMovimiento getMovimientoById(Long proveedorMovimientoId);

    List<OrdenPagoMovimiento> findMovimientosByIds(List<Long> proveedorMovimientoIds);

    /** Bloquea para escritura los movimientos por id ascendente; debe ser la primera lectura de la transacción. */
    void bloquearMovimientos(List<Long> proveedorMovimientoIds);

    OrdenPagoMovimiento createMovimiento(OrdenPagoMovimiento movimiento);

    void updateMovimientoCancelado(Long proveedorMovimientoId, BigDecimal cancelado);

    void updateMovimientoAsiento(Long proveedorMovimientoId, OffsetDateTime fechaContable, Integer ordenContable);

    boolean existsOrdenPago(Integer prefijo, Long numeroComprobante);

    Optional<OrdenPagoMovimiento> findLastOrdenPago(Integer prefijo);

    Optional<OrdenPagoMovimiento> findLastByComprobante(Integer prefijo, Integer comprobanteId);

    boolean existsTrazaContableByFactura(Long facturaId);

    List<OrdenPagoPago> findPagosByPagoId(Long proveedorMovimientoIdPago);

    List<OrdenPagoProveedorValor> findProveedorValoresByMovimientoId(Long proveedorMovimientoId);

    List<OrdenPagoValorMovimiento> findValorMovimientosByIds(List<Long> valorMovimientoIds);

}
