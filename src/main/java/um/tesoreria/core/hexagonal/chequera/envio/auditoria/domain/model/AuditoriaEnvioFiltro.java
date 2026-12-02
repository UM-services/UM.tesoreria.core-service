package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model;

import java.math.BigDecimal;

/**
 * Filtro de la auditoría de envíos: un documento y, opcionalmente, un lectivo y una sede.
 * {@code geograficaId} llega ya resuelto por {@code SedeAccessValidator} (null = todas).
 */
public record AuditoriaEnvioFiltro(
        BigDecimal personaId,
        Integer documentoId,
        Integer lectivoId,
        Integer geograficaId) {
}
