package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Resumen liviano de una cuota (sin asociaciones) para evaluar inconsistencias de importes,
 * vencimientos y código de barras sin disparar el N+1 de las relaciones EAGER.
 */
public record ChequeraCuotaInconsistencia(
        Long chequeraCuotaId,
        Long chequeraId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        OffsetDateTime vencimiento1,
        OffsetDateTime vencimiento2,
        OffsetDateTime vencimiento3,
        BigDecimal importe1,
        BigDecimal importe2,
        BigDecimal importe3,
        BigDecimal importe1Original,
        BigDecimal importe2Original,
        BigDecimal importe3Original,
        String codigoBarras) {
}
