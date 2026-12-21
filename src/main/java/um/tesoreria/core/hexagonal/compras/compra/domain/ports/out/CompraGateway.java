package um.tesoreria.core.hexagonal.compras.compra.domain.ports.out;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida de los comandos de compras y costos. El adaptador traduce cada operación a
 * los puertos públicos de los slices dueños de los datos, sin exponer sus modelos ni entidades.
 */
public interface CompraGateway {

    boolean hasPermission(Long userId, String clave);

    // Comprobantes / proveedores
    Optional<ComprobanteData> findComprobante(Integer comprobanteId);

    Optional<ProveedorData> findProveedor(Integer proveedorId);

    // Movimientos de proveedores
    Optional<MovimientoData> findMovimiento(Long proveedorMovimientoId);

    void updateMovimientoCancelado(Long proveedorMovimientoId, BigDecimal cancelado);

    void updateMovimientoFechaAnulacion(Long proveedorMovimientoId, OffsetDateTime fechaAnulacion);

    void deleteMovimiento(Long proveedorMovimientoId);

    List<MovimientoData> findMovimientosByProveedor(Integer proveedorId, Integer geograficaId);

    // Pagos aplicados
    List<PagoData> findPagosByMovimientoPago(Long proveedorMovimientoIdPago);

    void deletePagosByIds(List<Long> proveedorPagoIds);

    // Relación proveedor-valor
    List<ProveedorValorData> findProveedorValoresByMovimiento(Long proveedorMovimientoId);

    List<ProveedorValorData> findProveedorValoresByValorMovimiento(Long valorMovimientoId);

    Optional<ProveedorValorData> findLastProveedorValorByMovimiento(Long proveedorMovimientoId);

    ProveedorValorData createProveedorValor(Long proveedorMovimientoId, Integer orden, Long valorMovimientoId);

    void deleteProveedorValor(Long proveedorValorId);

    void deleteProveedorValoresByIds(List<Long> proveedorValorIds);

    // Valores movimientos
    Optional<ValorMovimientoData> findValorMovimiento(Long valorMovimientoId);

    ValorMovimientoData createValorMovimiento(ValorMovimientoData valorMovimiento);

    void updateValorMovimiento(Long valorMovimientoId, ValorMovimientoData valorMovimiento);

    void deleteValorMovimiento(Long valorMovimientoId);

    void deleteValorMovimientosByIds(List<Long> valorMovimientoIds);

    List<ValorMovimientoData> findValorMovimientosByOrdenPago(Long proveedorMovimientoId);

    // Banco movimientos
    Optional<BancoMovimientoData> findBancoMovimientoByValorMovimiento(Long valorMovimientoId);

    Long createBancoMovimiento(BancoMovimientoData bancoMovimiento);

    void updateBancoMovimiento(Long bancoMovimientoId, BancoMovimientoData bancoMovimiento);

    void deleteBancoMovimiento(Long bancoMovimientoId);

    void deleteBancoMovimientosByIds(List<Long> bancoMovimientoIds);

    Long nextBancoMovimientoOrden(Long bancariaId, OffsetDateTime fecha);

    // Artículos de factura y trazas
    List<ProveedorArticuloData> findProveedorArticulos(Long proveedorMovimientoId, boolean asignables);

    Optional<ProveedorArticuloData> findProveedorArticulo(Long proveedorArticuloId);

    void updateProveedorArticulo(Long proveedorArticuloId, BigDecimal asignado, BigDecimal entregado);

    void deleteProveedorArticulosByIds(List<Long> proveedorArticuloIds);

    void createProveedorArticuloTrack(Long proveedorMovimientoId, Long proveedorArticuloId, Long trackId,
                                      BigDecimal importe);

    void deleteProveedorArticuloTracksByIds(List<Long> proveedorArticuloIds);

    void deleteProveedorArticuloTrackByArticuloAndTrack(Long proveedorArticuloId, Long trackId);

    // Entregas y asignaciones
    Optional<EntregaData> findEntrega(Long entregaId);

    Long createEntrega(OffsetDateTime fecha, Integer ubicacionId, OffsetDateTime fechaContable,
                       Integer ordenContable, String tipo, Long trackId);

    void deleteEntrega(Long entregaId);

    List<EntregaDetalleData> findEntregaDetallesByEntrega(Long entregaId);

    List<EntregaDetalleData> findEntregaDetallesByMovimiento(Long proveedorMovimientoId);

    List<EntregaDetalleData> findEntregaDetallesByMovimientoAndOrden(Long proveedorMovimientoId, Integer orden);

    Long createEntregaDetalle(Long entregaId, Long articuloId, Long proveedorMovimientoId, Integer orden,
                              String concepto, BigDecimal cantidad, Long trackId);

    void deleteEntregaDetalle(Long entregaDetalleId);

    // Track
    Long createTrack(String descripcion);

    void deleteTrack(Long trackId);

    // Contabilidad
    AsientoData nextAsiento(OffsetDateTime fecha);

    int ejercicioBloqueado(OffsetDateTime fecha);

    void flush();

    boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable);

    boolean deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId);

    void saveAsiento(OffsetDateTime fechaContable, Integer ordenContable, Long proveedorMovimientoId,
                     String vinculo, List<LineaAsiento> lineas);

    void createAsientoHeader(OffsetDateTime fechaContable, Integer ordenContable, String vinculo, Long trackId);

    Long createCuentaMovimiento(OffsetDateTime fechaContable, Integer ordenContable, LineaAsiento linea);

    AsientoData contraAsiento(OffsetDateTime fechaContable, Integer ordenContable, OffsetDateTime fechaAnulacion);

    // Catálogos de valores y bancarias
    Optional<ValorData> findValor(Integer valorId);

    boolean existsValorMovimientoByBanco(Integer valorId, Long numero, Long bancariaIdOrigen);

    BigDecimal findBancariaNumeroCuenta(Long bancariaId);

    record ComprobanteData(Integer comprobanteId, String descripcion, Byte ordenPago, Byte debita) {
    }

    record ProveedorData(Integer proveedorId, String razonSocial, String cuit, BigDecimal numeroCuenta,
                         String ordenCheque) {
    }

    record MovimientoData(Long proveedorMovimientoId, Integer proveedorId, String nombreBeneficiario,
                          Integer prefijo, Long numeroComprobante, BigDecimal importe, BigDecimal cancelado,
                          OffsetDateTime fechaComprobante, OffsetDateTime fechaContable, Integer ordenContable,
                          OffsetDateTime fechaAnulacion, ComprobanteData comprobante, ProveedorData proveedor) {
    }

    record PagoData(Long proveedorPagoId, Long proveedorMovimientoIdFactura, BigDecimal importeAplicado) {
    }

    record ProveedorValorData(Long proveedorValorId, Long proveedorMovimientoId, Integer orden,
                              Long valorMovimientoId) {
    }

    record ValorMovimientoData(Long valorMovimientoId, Integer valorId, OffsetDateTime fechaEmision, Long numero,
                               Long bancariaIdOrigen, OffsetDateTime fechaEfectivizacion, BigDecimal importe,
                               String estado, String nombreTitular, String cuitTitular, Long reemplazo,
                               OffsetDateTime fechaContable, Integer ordenContable, String letras,
                               OffsetDateTime fechaContableAnulacion, Integer ordenContableAnulacion) {
    }

    record BancoMovimientoData(Long bancoMovimientoId, Long bancariaId, OffsetDateTime fecha, Long orden,
                               String tipo, String numeroComprobante, String concepto, BigDecimal importe,
                               BigDecimal numeroCuenta, Byte debita, OffsetDateTime fechaConciliacion,
                               Byte anulado, OffsetDateTime fechaContable, Integer ordenContable,
                               Long valorMovimientoId) {
    }

    record ProveedorArticuloData(Long proveedorArticuloId, Long proveedorMovimientoId, Integer orden,
                                 Long articuloId, String concepto, BigDecimal cantidad, BigDecimal entregado,
                                 BigDecimal asignado, Byte articuloDirecto) {
    }

    record EntregaData(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable, Long trackId) {
    }

    record EntregaDetalleData(Long entregaDetalleId, Long entregaId, Long proveedorMovimientoId, Integer orden,
                              BigDecimal cantidad, Long trackId, Long proveedorArticuloId) {
    }

    record ValorData(Integer valorId, String concepto, String categoria, BigDecimal numeroCuenta) {
    }

    record AsientoData(OffsetDateTime fechaContable, Integer ordenContable) {
    }

    record LineaAsiento(BigDecimal numeroCuenta, Byte debita, Integer comprobanteId, String concepto,
                        BigDecimal importe, Integer proveedorId, Long proveedorMovimientoId, Long trackId) {
    }
}
