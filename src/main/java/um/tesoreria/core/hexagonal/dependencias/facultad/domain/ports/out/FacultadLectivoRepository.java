package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;

import java.util.List;

public interface FacultadLectivoRepository {

    List<FacultadLectivo> findAllByLectivoIdAndFacultadIdIn(Integer lectivoId, List<Integer> facultadIds);
}
