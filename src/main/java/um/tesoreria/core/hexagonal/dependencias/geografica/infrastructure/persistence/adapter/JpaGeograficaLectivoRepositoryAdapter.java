package um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.out.GeograficaLectivoRepository;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.mapper.GeograficaLectivoMapper;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.repository.JpaGeograficaLectivoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaGeograficaLectivoRepositoryAdapter implements GeograficaLectivoRepository {

    private final JpaGeograficaLectivoRepository jpaRepository;
    private final GeograficaLectivoMapper mapper;

    @Override
    public List<GeograficaLectivo> findAllByLectivoId(Integer lectivoId) {
        return jpaRepository.findAllByLectivoId(lectivoId).stream().map(mapper::toDomain).toList();
    }
}
