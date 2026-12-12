package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Estado de habilitación manual de una persona en una facultad
 * ({@code tesestado}). La deuda actual se calcula sobre la chequera
 * seleccionada; la habilitación en sí es por persona + facultad + documento.
 */
public record HabilitacionDeudor(
        boolean existe,
        Long tesoreriaEstadoId,
        BigDecimal deudaActual,
        boolean manual,
        LocalDate fechaTope,
        String observaciones) {
}
