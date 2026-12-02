package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Evento del historial: {@code ENVIO}, {@code IMPRESION} o {@code CONTROL}.
 *
 * <p>Los campos son opcionales según el tipo; el frontend muestra sólo los que aplican.</p>
 */
public record AuditoriaEventoResponse(
        String tipo,
        String subtipo,
        OffsetDateTime fecha,
        OffsetDateTime fechaHasta,
        String estado,
        String origen,
        Long jobId,
        String operador,
        Integer intentos,
        String mensaje,
        Integer cantidad,
        Long referenciaId,
        List<AuditoriaCuotaResponse> cuotas) {
}
