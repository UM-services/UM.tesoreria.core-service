package um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;

import java.util.List;

public interface GeograficaLectivoRepository {

    List<GeograficaLectivo> findAllByLectivoId(Integer lectivoId);
}
