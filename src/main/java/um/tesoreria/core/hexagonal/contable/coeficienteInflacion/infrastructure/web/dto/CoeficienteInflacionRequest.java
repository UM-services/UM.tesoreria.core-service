package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto;

import java.math.BigDecimal;

public record CoeficienteInflacionRequest(Long coeficienteinflacionId, Integer anho, Integer mes,
                                          BigDecimal coeficiente) {
}
