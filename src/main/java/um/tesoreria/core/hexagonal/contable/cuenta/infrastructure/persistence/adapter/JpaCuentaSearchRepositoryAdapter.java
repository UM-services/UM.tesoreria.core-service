package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaSearch;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out.CuentaSearchRepository;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.mapper.CuentaMapper;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.repository.JpaCuentaSearchRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCuentaSearchRepositoryAdapter implements CuentaSearchRepository {

    private final JpaCuentaSearchRepository jpaRepository;
    private final CuentaMapper mapper;

    @Override
    public List<CuentaSearch> findAllByStrings(List<String> conditions, Boolean visible) {
        return jpaRepository.findAllByStrings(conditions, visible).stream()
                .map(mapper::toSearchDomain).toList();
    }
}
