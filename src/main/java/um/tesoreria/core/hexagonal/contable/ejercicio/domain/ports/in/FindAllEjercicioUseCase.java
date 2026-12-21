package um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;

import java.util.List;

public interface FindAllEjercicioUseCase {

    List<Ejercicio> findAll();
}
