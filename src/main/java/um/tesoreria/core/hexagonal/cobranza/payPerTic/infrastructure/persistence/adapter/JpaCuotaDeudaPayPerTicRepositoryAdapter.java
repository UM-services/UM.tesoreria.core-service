package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.CuotaDeudaPayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.CuotaDeudaPayPerTicRepository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.mapper.PayPerTicMapper;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.repository.JpaCuotaDeudaPayPerTicRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCuotaDeudaPayPerTicRepositoryAdapter implements CuotaDeudaPayPerTicRepository {

    private final JpaCuotaDeudaPayPerTicRepository jpaRepository;
    private final PayPerTicMapper mapper;

    @Override
    public List<CuotaDeudaPayPerTic> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaRepository.findAllByVencimiento1Between(desde, hasta).stream().map(mapper::toDomain).toList();
    }

}
