package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * Valor emitido que integra una orden de pago (tabla {@code valores}).
 *
 * <p>{@code fechaContable}/{@code ordenContable} apuntan al asiento del valor: en el alta legacy
 * cada valor genera su propio asiento con fecha de emisión. La anulación en ejercicio bloqueado
 * conserva la fecha y el orden del contraasiento.</p>
 */
public record ValorMovimiento(
        Long valorMovimientoId,
        Integer valorId,
        OffsetDateTime fechaEmision,
        Long numero,
        Long bancariaIdOrigen,
        OffsetDateTime fechaEfectivizacion,
        BigDecimal importe,
        String estado,
        String nombreTitular,
        String cuitTitular,
        Long reemplazo,
        OffsetDateTime fechaContable,
        Integer ordenContable,
        String letras,
        OffsetDateTime fechaContableAnulacion,
        Integer ordenContableAnulacion,
        LocalDateTime created,
        LocalDateTime updated) {

    public ValorMovimiento(
            Long valorMovimientoId,
            Integer valorId,
            OffsetDateTime fechaEmision,
            Long numero,
            Long bancariaIdOrigen,
            OffsetDateTime fechaEfectivizacion,
            BigDecimal importe,
            String estado,
            String nombreTitular,
            String cuitTitular,
            Long reemplazo,
            OffsetDateTime fechaContable,
            Integer ordenContable,
            String letras,
            OffsetDateTime fechaContableAnulacion,
            Integer ordenContableAnulacion) {
        this(valorMovimientoId, valorId, fechaEmision, numero, bancariaIdOrigen, fechaEfectivizacion,
                importe, estado, nombreTitular, cuitTitular, reemplazo, fechaContable, ordenContable,
                letras, fechaContableAnulacion, ordenContableAnulacion, null, null);
    }

    /** Compatibilidad con los constructores previos al agregado de los campos de anulación. */
    public ValorMovimiento(
            Long valorMovimientoId,
            Integer valorId,
            OffsetDateTime fechaEmision,
            Long numero,
            Long bancariaIdOrigen,
            OffsetDateTime fechaEfectivizacion,
            BigDecimal importe,
            String estado,
            String nombreTitular,
            String cuitTitular,
            Long reemplazo,
            OffsetDateTime fechaContable,
            Integer ordenContable,
            String letras) {
        this(valorMovimientoId, valorId, fechaEmision, numero, bancariaIdOrigen, fechaEfectivizacion,
                importe, estado, nombreTitular, cuitTitular, reemplazo, fechaContable, ordenContable,
                letras, null, null, null, null);
    }
}
