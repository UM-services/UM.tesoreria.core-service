package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Cuota tal como quedó en la copia de lo impreso. */
public record AuditoriaCuotaResponse(
        Integer productoId,
        Integer alternativaId,
        Integer cuotaId,
        String titulo,
        Integer mes,
        Integer anio,
        Integer cuotas,
        BigDecimal total,
        OffsetDateTime vencimiento1,
        BigDecimal importe1,
        OffsetDateTime vencimiento2,
        BigDecimal importe2,
        OffsetDateTime vencimiento3,
        BigDecimal importe3) {
}
