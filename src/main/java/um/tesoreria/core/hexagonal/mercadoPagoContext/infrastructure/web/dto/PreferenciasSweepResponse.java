package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto;

import lombok.Builder;
import lombok.Getter;

/** Resultado de una corrida del barrido de preferencias pendientes. */
@Getter
@Builder
public class PreferenciasSweepResponse {

    private final boolean dryRun;
    private final int procesadas;
    private final int creadas;
    private final int actualizadas;
    private final int consistentes;
    private final int omitidas;
    private final int errores;
    private final String motivoCorte;
    private final long duracionMs;

}
