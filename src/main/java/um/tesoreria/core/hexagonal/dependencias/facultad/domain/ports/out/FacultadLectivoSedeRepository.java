package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;

import java.util.List;

public interface FacultadLectivoSedeRepository {

    List<FacultadLectivoSede> findAllByLectivoId(Integer lectivoId);

    List<FacultadLectivoSede> findAllByLectivoIdAndGeograficaId(Integer lectivoId, Integer geograficaId);
}
