package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioEvento;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioEventoRepository;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.mapper.EnvioEventoMapper;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.repository.JpaEnvioEventoRepository;

@Component
@RequiredArgsConstructor
public class JpaEnvioEventoRepositoryAdapter implements EnvioEventoRepository {

    private final JpaEnvioEventoRepository repository;
    private final EnvioEventoMapper mapper;

    @Override
    public EnvioEvento save(EnvioEvento evento) {
        return mapper.toDomain(repository.save(mapper.toEntity(evento)));
    }

}
