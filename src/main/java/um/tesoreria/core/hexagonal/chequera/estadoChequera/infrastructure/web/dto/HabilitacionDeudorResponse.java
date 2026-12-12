package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HabilitacionDeudorResponse(
        boolean existe,
        Long tesoreriaEstadoId,
        BigDecimal deudaActual,
        boolean manual,
        LocalDate fechaTope,
        String observaciones) {
}
