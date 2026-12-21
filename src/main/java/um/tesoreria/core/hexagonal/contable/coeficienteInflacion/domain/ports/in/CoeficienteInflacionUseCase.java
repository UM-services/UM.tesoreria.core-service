package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;

import java.util.List;

public interface CoeficienteInflacionUseCase {

    List<CoeficienteInflacion> findAll();

    CoeficienteInflacion findByUnique(Integer anho, Integer mes);

    CoeficienteInflacion add(CoeficienteInflacion coeficienteInflacion);

    CoeficienteInflacion update(CoeficienteInflacion coeficienteInflacion, Long coeficienteInflacionId);

}
