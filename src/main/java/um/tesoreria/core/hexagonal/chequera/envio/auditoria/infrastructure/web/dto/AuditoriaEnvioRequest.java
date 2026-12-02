package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto;

import java.math.BigDecimal;

/** Filtro de la auditoría de envíos: el documento es obligatorio. */
public record AuditoriaEnvioRequest(
        BigDecimal personaId,
        Integer documentoId,
        Integer lectivoId,
        Integer geograficaId) {
}
