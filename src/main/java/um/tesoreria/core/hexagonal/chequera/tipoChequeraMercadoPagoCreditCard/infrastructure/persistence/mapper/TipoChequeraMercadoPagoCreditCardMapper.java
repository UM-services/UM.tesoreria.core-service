package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model.TipoChequeraMercadoPagoCreditCard;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.entity.TipoChequeraMercadoPagoCreditCardEntity;

@Component
public class TipoChequeraMercadoPagoCreditCardMapper {

    public TipoChequeraMercadoPagoCreditCard toDomain(TipoChequeraMercadoPagoCreditCardEntity entity) {
        if (entity == null) {
            return null;
        }
        return TipoChequeraMercadoPagoCreditCard.builder()
                .id(entity.getId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .alternativaId(entity.getAlternativaId())
                .installments(entity.getInstallments())
                .defaultInstallments(entity.getDefaultInstallments())
                .active(entity.getActive())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public TipoChequeraMercadoPagoCreditCardEntity toEntity(TipoChequeraMercadoPagoCreditCard domain) {
        if (domain == null) {
            return null;
        }
        return TipoChequeraMercadoPagoCreditCardEntity.builder()
                .id(domain.getId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .alternativaId(domain.getAlternativaId())
                .installments(domain.getInstallments())
                .defaultInstallments(domain.getDefaultInstallments())
                .active(domain.getActive())
                .build();
    }
}
