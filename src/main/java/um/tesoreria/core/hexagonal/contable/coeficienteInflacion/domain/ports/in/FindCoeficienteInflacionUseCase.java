package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;

public interface FindCoeficienteInflacionUseCase {

    /** @throws um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException si no hay registro */
    CoeficienteInflacion findByUnique(Integer anho, Integer mes);
}