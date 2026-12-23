package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.in.GetFacultadGrupoByGrupoUseCase;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FacultadGrupoService {

    private final GetFacultadGrupoByGrupoUseCase getFacultadGrupoByGrupoUseCase;

    public List<FacultadGrupo> findAllByGrupo(Integer grupo) {
        return getFacultadGrupoByGrupoUseCase.getFacultadGrupoByGrupo(grupo);
    }
}
