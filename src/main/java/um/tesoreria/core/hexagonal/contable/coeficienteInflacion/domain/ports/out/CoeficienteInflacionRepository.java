package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;

import java.util.Optional;

public interface CoeficienteInflacionRepository {

    Optional<CoeficienteInflacion> findByUnique(Integer anho, Integer mes);

    CoeficienteInflacion save(CoeficienteInflacion coeficienteInflacion);
}