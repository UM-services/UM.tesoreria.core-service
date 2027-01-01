package um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.out.PlanRepository;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.mapper.PlanMapper;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.persistence.repository.JpaPlanRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaPlanRepositoryAdapter implements PlanRepository {

    private final JpaPlanRepository jpaRepository;
    private final PlanMapper mapper;

    @Override
    public List<Plan> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Plan> findAllByFacultadId(Integer facultadId) {
        return jpaRepository.findAllByFacultadId(facultadId).stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public Optional<Plan> findByFacultadIdAndPlanId(Integer facultadId, Integer planId) {
        return jpaRepository.findByFacultadIdAndPlanId(facultadId, planId).map(mapper::toDomain);
    }

    @Override
    public Plan save(Plan plan) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(plan)));
    }

    @Override
    public List<Plan> saveAll(List<Plan> plans) {
        return jpaRepository.saveAll(plans.stream().map(mapper::toEntity).collect(Collectors.toList())).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }
}
