package um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadLectivoSedeRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.mapper.FacultadLectivoSedeMapper;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.repository.JpaFacultadLectivoSedeRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaFacultadLectivoSedeRepositoryAdapter implements FacultadLectivoSedeRepository {

    private final JpaFacultadLectivoSedeRepository jpaRepository;
    private final FacultadLectivoSedeMapper mapper;

    @Override
    public List<FacultadLectivoSede> findAllByLectivoId(Integer lectivoId) {
        return jpaRepository.findAllByLectivoId(lectivoId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<FacultadLectivoSede> findAllByLectivoIdAndGeograficaId(Integer lectivoId, Integer geograficaId) {
        return jpaRepository.findAllByLectivoIdAndGeograficaId(lectivoId, geograficaId).stream()
                .map(mapper::toDomain).toList();
    }
}
