package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraKey;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraKeyRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraViewMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraKeyRepositoryAdapter implements ChequeraKeyRepository {
    private final JpaChequeraKeyRepository repository;
    private final ChequeraViewMapper mapper;

    @Override
    public List<ChequeraKey> findAllByChequeraKeyInOrderByLectivoIdDesc(List<String> chequeraKeys) {
        return repository.findAllByChequeraKeyInOrderByLectivoIdDesc(chequeraKeys).stream()
                .map(mapper::toDomain).toList();
    }
}
