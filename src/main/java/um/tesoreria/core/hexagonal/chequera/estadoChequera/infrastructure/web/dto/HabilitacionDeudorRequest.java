package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto;

import java.time.LocalDate;

/**
 * Body de {@code PUT .../habilitacionDeudor}. La deuda la calcula el server.
 */
public record HabilitacionDeudorRequest(
        Boolean manual,
        LocalDate fechaTope,
        String observaciones) {
}
