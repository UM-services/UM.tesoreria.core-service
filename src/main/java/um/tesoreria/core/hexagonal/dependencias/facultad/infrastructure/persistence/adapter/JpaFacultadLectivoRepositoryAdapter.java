package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadLectivoRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.mapper.FacultadLectivoMapper;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.repository.JpaFacultadLectivoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaFacultadLectivoRepositoryAdapter implements FacultadLectivoRepository {

    private final JpaFacultadLectivoRepository jpaRepository;
    private final FacultadLectivoMapper mapper;

    @Override
    public List<FacultadLectivo> findAllByLectivoIdAndFacultadIdIn(Integer lectivoId, List<Integer> facultadIds) {
        return jpaRepository.findAllByLectivoIdAndFacultadIdIn(lectivoId, facultadIds).stream()
                .map(mapper::toDomain).toList();
    }
}
