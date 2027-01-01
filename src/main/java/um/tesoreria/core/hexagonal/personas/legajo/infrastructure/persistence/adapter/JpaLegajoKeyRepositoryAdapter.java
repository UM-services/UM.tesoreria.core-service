package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoKey;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.out.LegajoKeyRepository;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.mapper.LegajoKeyMapper;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.repository.JpaLegajoKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaLegajoKeyRepositoryAdapter implements LegajoKeyRepository {

    private final JpaLegajoKeyRepository jpaRepository;
    private final LegajoKeyMapper mapper;

    @Override
    public List<LegajoKey> findAllByUnifiedIn(List<String> keys) {
        return jpaRepository.findAllByUnifiedIn(keys).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<LegajoKey> findAllByFacultadIdAndUnifiedIn(Integer facultadId, List<String> keys) {
        return jpaRepository.findAllByFacultadIdAndUnifiedIn(facultadId, keys).stream()
                .map(mapper::toDomain).toList();
    }
}
