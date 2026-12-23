package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.PayPerTicRepository;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.mapper.PayPerTicMapper;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.persistence.repository.JpaPayPerTicRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaPayPerTicRepositoryAdapter implements PayPerTicRepository {

    private final JpaPayPerTicRepository jpaRepository;
    private final PayPerTicMapper mapper;

    @Override
    public List<PayPerTic> findAllByPaymentdateBetween(OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaRepository.findAllByPaymentdateBetween(desde, hasta).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<PayPerTic> findByPayperticId(String payperticId) {
        return jpaRepository.findByPayperticId(payperticId).map(mapper::toDomain);
    }

    @Override
    public Optional<PayPerTic> findById(String payperticId) {
        return jpaRepository.findById(payperticId).map(mapper::toDomain);
    }

    @Override
    public PayPerTic save(PayPerTic payPerTic) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(payPerTic)));
    }

    @Override
    public List<PayPerTic> saveAll(List<PayPerTic> pagos) {
        return jpaRepository.saveAll(pagos.stream().map(mapper::toEntity).toList()).stream()
                .map(mapper::toDomain).toList();
    }

}
