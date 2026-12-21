package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;

import java.util.List;

public interface GetFacultadLectivosByLectivoUseCase {

    List<FacultadLectivo> getByLectivoId(Integer lectivoId);
}
