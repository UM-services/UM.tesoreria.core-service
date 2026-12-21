package um.tesoreria.core.hexagonal.notificacion.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ValorMovimientoNotificacion(
        Long valorMovimientoId,
        Integer valorId,
        String nombreTitular,
        Long numero,
        OffsetDateTime fechaEmision,
        BigDecimal importe) {
}
