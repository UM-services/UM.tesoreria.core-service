package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.mapper.CarreraMapper;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.repository.JpaCarreraRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaCarreraRepositoryAdapter implements CarreraRepository {

    private final JpaCarreraRepository jpaRepository;
    private final CarreraMapper mapper;

    @Override
    public List<Carrera> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Carrera> findAllByFacultadIdOrderByUniqueIdDesc(Integer facultadId) {
        return jpaRepository.findAllByFacultadIdOrderByUniqueIdDesc(facultadId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Carrera> findByUniqueId(Long uniqueId) {
        return jpaRepository.findByUniqueId(uniqueId).map(mapper::toDomain);
    }

    @Override
    public Optional<Carrera> findByFacultadIdAndPlanIdAndCarreraId(Integer facultadId, Integer planId, Integer carreraId) {
        return jpaRepository.findByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId).map(mapper::toDomain);
    }

    @Override
    public Carrera save(Carrera carrera) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(carrera)));
    }

    @Override
    public List<Carrera> saveAll(List<Carrera> carreras) {
        return jpaRepository.saveAll(carreras.stream().map(mapper::toEntity).collect(Collectors.toList())).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }
}
