package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;

import java.util.List;

public interface GetFacultadLectivoSedesByDisenhoUseCase {

    List<FacultadLectivoSede> getByDisenho(Integer lectivoId, Integer geograficaId);
}
