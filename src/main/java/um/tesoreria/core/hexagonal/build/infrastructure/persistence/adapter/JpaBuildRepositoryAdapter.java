package um.tesoreria.core.hexagonal.build.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import um.tesoreria.core.hexagonal.build.domain.ports.out.BuildRepository;
import um.tesoreria.core.hexagonal.build.infrastructure.persistence.mapper.BuildMapper;
import um.tesoreria.core.hexagonal.build.infrastructure.persistence.repository.JpaBuildRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaBuildRepositoryAdapter implements BuildRepository {

    private final JpaBuildRepository jpaRepository;
    private final BuildMapper mapper;

    @Override
    public Optional<Build> findTopByOrderByBuildDesc() {
        return jpaRepository.findTopByOrderByBuildDesc().map(mapper::toDomain);
    }

    @Override
    public Build save(Build build) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(build)));
    }
}
