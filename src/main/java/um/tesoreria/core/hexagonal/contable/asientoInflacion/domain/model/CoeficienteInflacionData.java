package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model;

import java.math.BigDecimal;

public record CoeficienteInflacionData(Long coeficienteinflacionId, Integer anho, Integer mes,
                                       BigDecimal coeficiente) {
    public CoeficienteInflacionData withCoeficiente(BigDecimal nuevo) {
        return new CoeficienteInflacionData(coeficienteinflacionId, anho, mes, nuevo);
    }
}
