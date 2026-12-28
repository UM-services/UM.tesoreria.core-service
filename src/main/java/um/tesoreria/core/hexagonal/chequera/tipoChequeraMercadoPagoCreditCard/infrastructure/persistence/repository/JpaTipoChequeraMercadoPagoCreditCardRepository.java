package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.entity.TipoChequeraMercadoPagoCreditCardEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaTipoChequeraMercadoPagoCreditCardRepository
        extends JpaRepository<TipoChequeraMercadoPagoCreditCardEntity, UUID> {

    List<TipoChequeraMercadoPagoCreditCardEntity> findAllByActive(Byte active);

    Optional<TipoChequeraMercadoPagoCreditCardEntity> findByTipoChequeraIdAndAlternativaId(Integer tipoChequeraId,
                                                                                         Integer alternativaId);
}
