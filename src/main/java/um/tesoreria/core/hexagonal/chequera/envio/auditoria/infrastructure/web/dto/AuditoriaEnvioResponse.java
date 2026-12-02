package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

import java.time.OffsetDateTime;
import java.util.List;

/** Historial de una chequera del documento consultado. */
public record AuditoriaEnvioResponse(
        Long chequeraId,
        Integer facultadId,
        String facultadNombre,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer lectivoId,
        String lectivoNombre,
        Integer geograficaId,
        String tipoChequera,
        String personaNombre,
        boolean enviado,
        String estado,
        String solicitudEstado,
        OffsetDateTime ultimoEnvio,
        List<String> destinatarios,
        List<AuditoriaEventoResponse> eventos) {
}
