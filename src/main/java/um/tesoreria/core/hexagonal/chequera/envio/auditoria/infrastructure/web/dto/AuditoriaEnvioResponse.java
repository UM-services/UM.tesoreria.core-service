package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

import java.time.OffsetDateTime;
import java.util.List;

/** Historial de una chequera del documento consultado. */
public record AuditoriaEnvioResponse(
        Long chequeraId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer lectivoId,
        Integer geograficaId,
        String tipoChequera,
        String personaNombre,
        boolean enviado,
        String estado,
        OffsetDateTime ultimoEnvio,
        List<String> destinatarios,
        List<AuditoriaEventoResponse> eventos) {
}
