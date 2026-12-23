package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model.TipoChequeraMercadoPagoCreditCard;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TipoChequeraMercadoPagoCreditCardRepository {

    List<TipoChequeraMercadoPagoCreditCard> findAllByActive(Byte active);

    Optional<TipoChequeraMercadoPagoCreditCard> findByTipoChequeraIdAndAlternativaId(Integer tipoChequeraId,
                                                                                    Integer alternativaId);

    Optional<TipoChequeraMercadoPagoCreditCard> findById(UUID id);

    TipoChequeraMercadoPagoCreditCard save(TipoChequeraMercadoPagoCreditCard card);
}
