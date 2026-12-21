package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacionValor;

import java.math.BigDecimal;
import java.util.Optional;

public interface CoeficienteInflacionAsientoUseCase {
    Optional<CoeficienteInflacionValor> findCoeficiente(Integer anho, Integer mes);
    void saveCoeficiente(Long coeficienteinflacionId, Integer anho, Integer mes, BigDecimal coeficiente);
}
