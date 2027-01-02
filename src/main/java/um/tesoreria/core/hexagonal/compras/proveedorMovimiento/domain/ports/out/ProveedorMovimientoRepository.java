package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ProveedorMovimientoRepository {

    Optional<ProveedorMovimiento> findById(Long proveedorMovimientoId);

    ProveedorMovimiento save(ProveedorMovimiento proveedorMovimiento);

    void deleteById(Long proveedorMovimientoId);

    void delete(ProveedorMovimiento proveedorMovimiento);

    List<ProveedorMovimiento> findAllByComprobanteIdAndFechaComprobanteBetween(Integer comprobanteId,
                                                                              OffsetDateTime fechaInicio,
                                                                              OffsetDateTime fechaFinal);

    List<ProveedorMovimiento> findAllByIds(List<Long> proveedorMovimientoIds);

    /** Lectura con bloqueo de escritura, por id ascendente; debe ser la primera lectura de la transacción. */
    List<ProveedorMovimiento> lockAllByIds(List<Long> proveedorMovimientoIds);

    List<ProveedorMovimiento> findAllByComprobanteIdAndPrefijoAndFechaAnulacionNotNull(Integer comprobanteId,
                                                                                        Integer prefijo);

    List<ProveedorMovimiento> findAllByComprobanteIdAndPrefijoAndNetoSinDescuentoAndNombreBeneficiarioStartingWithAndConceptoStartingWith(
            Integer comprobanteId, Integer prefijo, BigDecimal netoSinDescuento,
            String nombreBeneficiario, String concepto);

    List<ProveedorMovimiento> findAllByProveedorId(Integer proveedorId);

    List<ProveedorMovimiento> findAllByProveedorIdAndGeograficaId(Integer proveedorId, Integer geograficaId);

    List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetween(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta);

    List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetweenAndGeograficaId(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, Integer geograficaId);

    List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndFechaAnulacionIsNull(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, List<Integer> comprobanteIds);

    List<ProveedorMovimiento> findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndGeograficaIdAndFechaAnulacionIsNull(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta,
            List<Integer> comprobanteIds, Integer geograficaId);

    List<ProveedorMovimiento> findAllByFechaComprobanteBetweenAndFechaAnulacionIsNullAndComprobanteIdNot(
            OffsetDateTime fechaDesde, OffsetDateTime fechaHasta, Integer comprobanteId);

    Optional<ProveedorMovimiento> findByPrefijoAndNumeroComprobanteAndComprobanteIdIn(
            Integer prefijo, Long numeroComprobante, List<Integer> comprobanteIds);

    /** Clave de unicidad del legacy para facturas: (proveedor, comprobante, prefijo, número). */
    Optional<ProveedorMovimiento> findByProveedorIdAndComprobanteIdAndPrefijoAndNumeroComprobante(
            Integer proveedorId, Integer comprobanteId, Integer prefijo, Long numeroComprobante);

    Optional<ProveedorMovimiento> findTopByPrefijoAndComprobanteIdInOrderByNumeroComprobanteDesc(
            Integer prefijo, List<Integer> comprobanteIds);

    List<Long> findDistinctProveedorMovimientoIdsForCostAdjustment();

    List<FacturaPendienteMovimiento> findForFacturaPendiente(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

    List<ProveedorMovimiento> findAllByIdsSortedByFechaComprobanteDesc(List<Long> proveedorMovimientoIds);

    List<Long> findOrdenPagoIds(OffsetDateTime fechaDesde,
                                OffsetDateTime fechaHasta,
                                OffsetDateTime desde,
                                OffsetDateTime hastaExclusivo,
                                Integer geograficaId,
                                Integer proveedorId);

    List<ProveedorMovimientoOrdenPago> findOrdenesPago(List<Long> proveedorMovimientoIds,
                                                       String texto,
                                                       List<Long> idsPorTitular);

    Optional<ProveedorMovimientoOrdenPago> findOrdenPagoById(Long proveedorMovimientoId);

    Optional<ProveedorMovimientoOrdenPago> updateOrdenPagoDatos(Long proveedorMovimientoId,
                                                               String nombreBeneficiario,
                                                               String concepto);

    Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable);

}