package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto;

import java.time.OffsetDateTime;

public record BandejaEnvioResumenResponse(
        Integer lectivoId,
        Integer facultadId,
        Integer geograficaId,
        long total,
        long enviadas,
        long pendientes,
        long sinCorreo,
        long fallidas,
        long omitidas,
        OffsetDateTime ultimoEnvio,
        Long jobId,
        String jobEstado) {
}
