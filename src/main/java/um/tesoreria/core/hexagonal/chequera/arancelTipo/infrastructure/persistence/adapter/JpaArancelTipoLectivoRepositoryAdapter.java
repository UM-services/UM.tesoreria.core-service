package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipoLectivo;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.out.ArancelTipoLectivoRepository;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.mapper.ArancelTipoLectivoMapper;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.repository.JpaArancelTipoLectivoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaArancelTipoLectivoRepositoryAdapter implements ArancelTipoLectivoRepository {

    private final JpaArancelTipoLectivoRepository repository;
    private final ArancelTipoLectivoMapper mapper;

    @Override
    public List<ArancelTipoLectivo> findAllByLectivoIdIn(List<Integer> lectivoIds) {
        return repository.findAllByLectivoIdIn(lectivoIds).stream()
                .map(mapper::toDomainModel).toList();
    }

}
