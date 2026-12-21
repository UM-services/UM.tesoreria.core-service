package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFecha;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.dto.TipoPagoFechaResponse;

@Component
public class TipoPagoFechaDtoMapper {

    public TipoPagoFechaResponse toResponse(TipoPagoFecha model) {
        if (model == null) {
            return null;
        }
        return TipoPagoFechaResponse.builder()
                .uniqueId(model.getUniqueId())
                .tipoPagoId(model.getTipoPagoId())
                .fecha(model.getFecha())
                .build();
    }
}
