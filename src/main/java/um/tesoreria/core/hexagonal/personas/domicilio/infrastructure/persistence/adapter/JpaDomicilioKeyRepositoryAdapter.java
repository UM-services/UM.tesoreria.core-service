package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioKey;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioKeyRepository;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.mapper.DomicilioKeyMapper;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.repository.JpaDomicilioKeyRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaDomicilioKeyRepositoryAdapter implements DomicilioKeyRepository {

    private final JpaDomicilioKeyRepository jpaRepository;
    private final DomicilioKeyMapper mapper;

    @Override
    public List<DomicilioKey> findAllByUnifiedIn(List<String> keys) {
        return jpaRepository.findAllByUnifiedIn(keys).stream().map(mapper::toDomain).toList();
    }
}
