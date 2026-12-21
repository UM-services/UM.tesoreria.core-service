package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;

import java.util.List;
import java.util.Optional;

public interface CoeficienteInflacionRepository {

    List<CoeficienteInflacion> findAll();

    Optional<CoeficienteInflacion> findByAnhoAndMes(Integer anho, Integer mes);

    Optional<CoeficienteInflacion> findById(Long coeficienteInflacionId);

    CoeficienteInflacion save(CoeficienteInflacion coeficienteInflacion);

}
