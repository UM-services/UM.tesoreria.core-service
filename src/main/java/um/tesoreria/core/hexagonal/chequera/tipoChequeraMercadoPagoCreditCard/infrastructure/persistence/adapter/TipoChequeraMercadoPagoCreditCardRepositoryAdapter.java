package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model.TipoChequeraMercadoPagoCreditCard;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.ports.out.TipoChequeraMercadoPagoCreditCardRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.mapper.TipoChequeraMercadoPagoCreditCardMapper;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.repository.JpaTipoChequeraMercadoPagoCreditCardRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TipoChequeraMercadoPagoCreditCardRepositoryAdapter
        implements TipoChequeraMercadoPagoCreditCardRepository {

    private final JpaTipoChequeraMercadoPagoCreditCardRepository repository;
    private final TipoChequeraMercadoPagoCreditCardMapper mapper;

    @Override
    public List<TipoChequeraMercadoPagoCreditCard> findAllByActive(Byte active) {
        return repository.findAllByActive(active).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<TipoChequeraMercadoPagoCreditCard> findByTipoChequeraIdAndAlternativaId(
            Integer tipoChequeraId, Integer alternativaId) {
        return repository.findByTipoChequeraIdAndAlternativaId(tipoChequeraId, alternativaId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<TipoChequeraMercadoPagoCreditCard> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public TipoChequeraMercadoPagoCreditCard save(TipoChequeraMercadoPagoCreditCard card) {
        return mapper.toDomain(repository.save(mapper.toEntity(card)));
    }
}
