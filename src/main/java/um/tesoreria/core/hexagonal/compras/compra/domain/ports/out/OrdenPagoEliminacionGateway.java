package um.tesoreria.core.hexagonal.compras.compra.domain.ports.out;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida de la eliminación de órdenes de pago anuladas. El adaptador traduce cada lectura a
 * los puertos públicos de los slices dueños de los datos; el borrado en sí lo hace {@code CompraService}.
 */
public interface OrdenPagoEliminacionGateway {

    /**
     * Bloquea para escritura la orden, sus aplicaciones y sus facturas (por id ascendente). Debe ser lo
     * primero que lee la transacción. Un bloqueo vencido sale como {@code ConcurrencyFailureException}.
     */
    void bloquear(Long ordenPagoId);

    Optional<MovimientoData> findMovimiento(Long proveedorMovimientoId);

    List<MovimientoData> findEliminables(Integer ejercicioId);

    List<AplicacionData> findAplicacionesByOrden(Long ordenPagoId);

    List<AplicacionData> findAplicacionesByFactura(Long facturaId);

    List<Long> findValorMovimientoIdsByOrden(Long ordenPagoId);

    List<Long> findOrdenIdsByValorMovimiento(Long valorMovimientoId);

    Optional<ValorData> findValorMovimiento(Long valorMovimientoId);

    Optional<BancoData> findBancoMovimientoByValorMovimiento(Long valorMovimientoId);

    boolean tieneCostosAsignados(Long proveedorMovimientoId);

    boolean referenciadaPorAsientos(Long proveedorMovimientoId);

    Optional<EjercicioData> findEjercicio(Integer ejercicioId);

    Optional<EjercicioData> findEjercicioByFecha(OffsetDateTime fecha);

    /** Sede del usuario, o {@code null} si tiene alcance central. */
    Integer resolverGeografica(Long userId);

    /** Rechaza si el usuario no tiene alcance sobre la sede. */
    void validarGeografica(Long userId, Integer geograficaId);

    record MovimientoData(Long proveedorMovimientoId, Integer comprobanteId, Integer prefijo,
                          Long numeroComprobante, OffsetDateTime fechaComprobante, OffsetDateTime fechaContable,
                          OffsetDateTime fechaAnulacion, String nombreBeneficiario, String concepto,
                          BigDecimal importe, BigDecimal cancelado, Integer geograficaId) {
    }

    record AplicacionData(Long proveedorPagoId, Long ordenPagoId, Long facturaId, BigDecimal importeAplicado) {
    }

    record ValorData(Long valorMovimientoId, String estado, OffsetDateTime fechaEmision,
                     OffsetDateTime fechaEfectivizacion, OffsetDateTime fechaContable,
                     OffsetDateTime fechaContableAnulacion) {
    }

    record BancoData(Long bancoMovimientoId, OffsetDateTime fecha, OffsetDateTime fechaConciliacion,
                     OffsetDateTime fechaContable) {
    }

    record EjercicioData(Integer ejercicioId, boolean bloqueado) {
    }
}
