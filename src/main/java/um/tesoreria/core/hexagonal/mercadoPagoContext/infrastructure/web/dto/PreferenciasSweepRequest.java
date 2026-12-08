package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto;

/** Body opcional del disparo manual del barrido. Si {@code dryRun} falta, escribe. */
public record PreferenciasSweepRequest(Boolean dryRun) {
}
