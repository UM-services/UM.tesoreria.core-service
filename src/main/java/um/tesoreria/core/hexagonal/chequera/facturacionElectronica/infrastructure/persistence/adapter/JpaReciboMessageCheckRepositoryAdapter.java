package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboMessageCheck;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.ReciboMessageCheckRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper.ReciboMessageCheckMapper;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository.JpaReciboMessageCheckRepository;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JpaReciboMessageCheckRepositoryAdapter implements ReciboMessageCheckRepository {

    private final JpaReciboMessageCheckRepository jpaRepository;
    private final ReciboMessageCheckMapper mapper;

    @Override
    public Optional<ReciboMessageCheck> findByReciboMessageCheckId(UUID reciboMessageCheckId) {
        return jpaRepository.findByReciboMessageCheckId(reciboMessageCheckId).map(mapper::toDomain);
    }

    @Override
    public ReciboMessageCheck save(ReciboMessageCheck reciboMessageCheck) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(reciboMessageCheck)));
    }

}
