package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.out.ChequeraMessageCheckRepository;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.mapper.ChequeraMessageCheckMapper;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.repository.JpaChequeraMessageCheckRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraMessageCheckRepositoryAdapter implements ChequeraMessageCheckRepository {

    private final JpaChequeraMessageCheckRepository jpaRepository;
    private final ChequeraMessageCheckMapper mapper;

    @Override
    public Optional<ChequeraMessageCheck> findByChequeraMessageCheckId(UUID chequeraMessageCheckId) {
        return jpaRepository.findByChequeraMessageCheckId(chequeraMessageCheckId).map(mapper::toDomain);
    }

    @Override
    public List<ChequeraMessageCheck> findAllByChequeraSerieIdIn(Collection<Long> chequeraSerieIds) {
        return jpaRepository.findAllByChequeraSerieIdIn(chequeraSerieIds).stream()
                .map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public ChequeraMessageCheck save(ChequeraMessageCheck chequeraMessageCheck) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(chequeraMessageCheck)));
    }

}
