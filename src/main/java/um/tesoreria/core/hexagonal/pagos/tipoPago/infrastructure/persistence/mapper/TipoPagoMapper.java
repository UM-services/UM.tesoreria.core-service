package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.entity.TipoPagoEntity;

@Component
public class TipoPagoMapper {

    public TipoPago toDomain(TipoPagoEntity entity) {
        if (entity == null) return null;
        return TipoPago.builder()
                .tipoPagoId(entity.getTipoPagoId())
                .nombre(entity.getNombre())
                .build();
    }

    public TipoPagoEntity toEntity(TipoPago domain) {
        if (domain == null) return null;
        TipoPagoEntity entity = new TipoPagoEntity();
        entity.setTipoPagoId(domain.getTipoPagoId());
        entity.setNombre(domain.getNombre());
        return entity;
    }
}
