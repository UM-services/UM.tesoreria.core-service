package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraKeyRepository;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.mapper.CarreraKeyMapper;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.repository.JpaCarreraKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCarreraKeyRepositoryAdapter implements CarreraKeyRepository {

    private final JpaCarreraKeyRepository jpaRepository;
    private final CarreraKeyMapper mapper;

    @Override
    public List<CarreraKey> findAllByFacultadId(Integer facultadId) {
        return jpaRepository.findAllByFacultadId(facultadId).stream().map(mapper::toDomain).toList();
    }
}
