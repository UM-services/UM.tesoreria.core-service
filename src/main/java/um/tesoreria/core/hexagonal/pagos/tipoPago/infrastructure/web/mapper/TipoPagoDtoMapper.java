package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.dto.TipoPagoResponse;

@Component
public class TipoPagoDtoMapper {

    public TipoPagoResponse toResponse(TipoPago domain) {
        if (domain == null) return null;
        return TipoPagoResponse.builder()
                .tipoPagoId(domain.getTipoPagoId())
                .nombre(domain.getNombre())
                .build();
    }
}
