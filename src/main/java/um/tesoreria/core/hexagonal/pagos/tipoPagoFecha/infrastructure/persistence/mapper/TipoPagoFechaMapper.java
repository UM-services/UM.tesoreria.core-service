package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaAcreditacion;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaPago;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.entity.TipoPagoFechaAcreditacionEntity;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.persistence.entity.TipoPagoFechaPagoEntity;

@Component
public class TipoPagoFechaMapper {

    public TipoPagoFechaAcreditacion toDomain(TipoPagoFechaAcreditacionEntity entity) {
        if (entity == null) {
            return null;
        }
        return TipoPagoFechaAcreditacion.builder()
                .uniqueId(entity.getUniqueId())
                .tipoPagoId(entity.getTipoPagoId())
                .fechaAcreditacion(entity.getFechaAcreditacion())
                .build();
    }

    public TipoPagoFechaPago toDomain(TipoPagoFechaPagoEntity entity) {
        if (entity == null) {
            return null;
        }
        return TipoPagoFechaPago.builder()
                .uniqueId(entity.getUniqueId())
                .tipoPagoId(entity.getTipoPagoId())
                .fechaPago(entity.getFechaPago())
                .build();
    }
}
