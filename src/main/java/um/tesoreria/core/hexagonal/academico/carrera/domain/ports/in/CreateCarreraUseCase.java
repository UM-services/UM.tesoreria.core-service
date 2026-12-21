package um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;

public interface CreateCarreraUseCase {
    Carrera createCarrera(Carrera carrera);
}
