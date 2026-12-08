package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto;

/**
 * Body opcional para verificar la consistencia de una cuota con su contexto de Mercado Pago.
 * Si {@code dryRun} falta o es {@code false}, la verificación escribe.
 */
public record ConsistenciaContextoRequest(Boolean dryRun) {
}
