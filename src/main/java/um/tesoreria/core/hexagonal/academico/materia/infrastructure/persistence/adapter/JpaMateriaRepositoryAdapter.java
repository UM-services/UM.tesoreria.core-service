package um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.out.MateriaRepository;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.mapper.MateriaMapper;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.repository.JpaMateriaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaMateriaRepositoryAdapter implements MateriaRepository {

    private final JpaMateriaRepository jpaRepository;
    private final MateriaMapper mapper;

    @Override
    public List<Materia> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Materia> findAllByFacultadId(Integer facultadId) {
        return jpaRepository.findAllByFacultadId(facultadId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Materia> findByFacultadIdAndPlanIdAndMateriaId(Integer facultadId, Integer planId, String materiaId) {
        return jpaRepository.findByFacultadIdAndPlanIdAndMateriaId(facultadId, planId, materiaId)
                .map(mapper::toDomain);
    }
}
