package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import java.util.List;

public interface GetFacultadGrupoByGrupoUseCase {
    List<FacultadGrupo> getFacultadGrupoByGrupo(int grupo);
}
