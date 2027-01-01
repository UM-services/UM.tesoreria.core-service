package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.in.GetFacultadGrupoByGrupoUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.out.FacultadGrupoRepository;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetFacultadGrupoByGrupoUseCaseImpl implements GetFacultadGrupoByGrupoUseCase {
    private final FacultadGrupoRepository repository;

    @Override
    public List<FacultadGrupo> getFacultadGrupoByGrupo(int grupo) {
        return repository.findAllByGrupo(grupo);
    }
}
