package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model;

import java.math.BigDecimal;

public record CoeficienteInflacionValor(Long coeficienteinflacionId, Integer anho, Integer mes,
                                        BigDecimal coeficiente) {
}
