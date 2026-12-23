package um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;

import java.util.List;

public interface GetGeograficaLectivoByLectivoUseCase {

    List<GeograficaLectivo> getByLectivoId(Integer lectivoId);
}
