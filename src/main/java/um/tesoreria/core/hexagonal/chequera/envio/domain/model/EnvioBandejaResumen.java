package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

import java.time.OffsetDateTime;

/**
 * Contadores de la bandeja por alcance (lectivo + facultad + sede).
 *
 * <p>{@code pendientes} excluye enviadas, fallidas y omitidas. {@code sinCorreo} cuenta las
 * pendientes sin correo válido en el domicilio (misma validación que usa el padrón).
 * {@code jobId}/{@code jobEstado} reflejan el último job de envío activo del alcance, si existe.</p>
 */
public record EnvioBandejaResumen(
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
