package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.out.FacultadGrupoRepository;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.mapper.FacultadGrupoMapper;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.repository.JpaFacultadGrupoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaFacultadGrupoRepositoryAdapter implements FacultadGrupoRepository {

    private final JpaFacultadGrupoRepository jpaRepository;
    private final FacultadGrupoMapper mapper;

    @Override
    public List<FacultadGrupo> findAllByGrupo(int grupo) {
        return jpaRepository.findAllByGrupo(grupo).stream().map(mapper::toDomain).collect(Collectors.toList());
    }
}
