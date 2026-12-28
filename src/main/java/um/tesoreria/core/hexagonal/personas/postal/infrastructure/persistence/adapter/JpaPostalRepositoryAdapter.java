package um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;
import um.tesoreria.core.hexagonal.personas.postal.domain.ports.out.PostalRepository;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.mapper.PostalMapper;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.repository.JpaPostalRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPostalRepositoryAdapter implements PostalRepository {

    private final JpaPostalRepository jpaRepository;
    private final PostalMapper mapper;

    @Override
    public Optional<Postal> findByCodigopostal(Integer codigopostal) {
        return jpaRepository.findByCodigopostal(codigopostal).map(mapper::toDomain);
    }

}
