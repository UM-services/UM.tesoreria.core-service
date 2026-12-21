package um.tesoreria.core.hexagonal.dependencias.ubicacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.model.Ubicacion;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.ports.out.UbicacionRepository;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.infrastructure.persistence.entity.UbicacionEntity;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.infrastructure.persistence.mapper.UbicacionMapper;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.infrastructure.persistence.repository.JpaUbicacionRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaUbicacionRepositoryAdapter implements UbicacionRepository {
    private final JpaUbicacionRepository jpaUbicacionRepository;
    private final UbicacionMapper mapper;
    private final GetDependenciaByIdUseCase getDependenciaByIdUseCase;

    @Override
    public List<Ubicacion> findAll() {
        Map<Integer, Optional<Integer>> geograficas = new HashMap<>();
        return jpaUbicacionRepository.findAll().stream()
                .map(entity -> toDomain(entity, geograficas))
                .collect(Collectors.toList());
    }

    @Override
    public List<Ubicacion> findAllByGeograficaId(Integer geograficaId) {
        Map<Integer, Optional<Integer>> geograficas = new HashMap<>();
        return jpaUbicacionRepository.findAllByDependenciaIdNotNull().stream()
                .map(entity -> toDomain(entity, geograficas))
                .filter(u -> Objects.equals(u.getGeograficaId(), geograficaId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Ubicacion> findById(Integer ubicacionId) {
        return jpaUbicacionRepository.findById(ubicacionId)
                .map(entity -> toDomain(entity, new HashMap<>()));
    }

    private Ubicacion toDomain(UbicacionEntity entity, Map<Integer, Optional<Integer>> geograficas) {
        Ubicacion domain = mapper.toDomainModel(entity);
        if (domain == null || entity.getDependenciaId() == null) {
            return domain;
        }
        domain.setGeograficaId(geograficas
                .computeIfAbsent(entity.getDependenciaId(), id ->
                        getDependenciaByIdUseCase.getById(id).map(dependencia -> dependencia.getGeograficaId()))
                .orElse(null));
        return domain;
    }
}
