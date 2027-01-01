package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import java.util.List;
import java.util.Optional;

public interface FacultadGrupoRepository {
    List<FacultadGrupo> findAllByGrupo(int grupo);
}
