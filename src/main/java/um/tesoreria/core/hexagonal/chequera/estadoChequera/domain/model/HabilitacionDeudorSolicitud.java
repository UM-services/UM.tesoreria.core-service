package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model;

import java.time.LocalDate;

/**
 * Datos que se guardan en {@code tesestado}. La deuda no viaja desde el
 * cliente: la calcula el core con la misma fuente que el legacy.
 */
public record HabilitacionDeudorSolicitud(
        boolean manual,
        LocalDate fechaTope,
        String observaciones) {
}
