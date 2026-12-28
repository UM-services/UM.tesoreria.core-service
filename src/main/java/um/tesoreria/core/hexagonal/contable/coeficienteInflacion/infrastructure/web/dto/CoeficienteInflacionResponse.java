package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CoeficienteInflacionResponse(Long coeficienteinflacionId, Integer anho, Integer mes,
                                           BigDecimal coeficiente, LocalDateTime created, LocalDateTime updated) {
}
