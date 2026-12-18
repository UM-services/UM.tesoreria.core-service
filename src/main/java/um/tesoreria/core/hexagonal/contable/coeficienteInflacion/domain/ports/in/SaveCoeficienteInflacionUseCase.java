package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;

import java.math.BigDecimal;

public interface SaveCoeficienteInflacionUseCase {

    /** Crea el coeficiente del mes o actualiza el existente (una sola fila por año y mes). */
    CoeficienteInflacion guardar(Integer anho, Integer mes, BigDecimal coeficiente);
}