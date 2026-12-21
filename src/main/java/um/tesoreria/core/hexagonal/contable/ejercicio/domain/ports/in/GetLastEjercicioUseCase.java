package um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;

import java.util.Optional;

public interface GetLastEjercicioUseCase {

    Optional<Ejercicio> getLastEjercicio();
}
