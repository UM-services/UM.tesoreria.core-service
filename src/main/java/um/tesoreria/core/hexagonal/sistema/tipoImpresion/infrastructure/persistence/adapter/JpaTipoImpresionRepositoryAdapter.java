package um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.model.TipoImpresion;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.ports.out.TipoImpresionRepository;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.mapper.TipoImpresionMapper;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.repository.JpaTipoImpresionRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaTipoImpresionRepositoryAdapter implements TipoImpresionRepository {

    private final JpaTipoImpresionRepository jpaRepository;
    private final TipoImpresionMapper mapper;

    @Override
    public Optional<TipoImpresion> findByTipoImpresionId(Integer tipoImpresionId) {
        return jpaRepository.findByTipoImpresionId(tipoImpresionId).map(mapper::toDomain);
    }

}
