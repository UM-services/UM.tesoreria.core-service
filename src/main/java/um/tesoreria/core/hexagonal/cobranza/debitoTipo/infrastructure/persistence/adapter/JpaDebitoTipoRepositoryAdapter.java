package um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.out.DebitoTipoRepository;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.mapper.DebitoTipoMapper;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.infrastructure.persistence.repository.JpaDebitoTipoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaDebitoTipoRepositoryAdapter implements DebitoTipoRepository {

    private final JpaDebitoTipoRepository jpaRepository;
    private final DebitoTipoMapper mapper;

    @Override
    public Optional<DebitoTipo> findById(Integer debitoTipoId) {
        return jpaRepository.findByDebitoTipoId(debitoTipoId).map(mapper::toDomain);
    }
}
