package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.IngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.entity.IngresoAsientoEntity;

@Component
public class IngresoAsientoMapper {

    public IngresoAsiento toDomain(IngresoAsientoEntity entity) {
        return IngresoAsiento.builder().ingresoAsientoId(entity.getIngresoAsientoId())
                .tipoPagoId(entity.getTipoPagoId()).fechaContable(entity.getFechaContable())
                .ordenContable(entity.getOrdenContable()).created(entity.getCreated())
                .updated(entity.getUpdated()).build();
    }

}
