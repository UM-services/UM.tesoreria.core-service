package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoEntregadoEntity;

@Component
public class OrdenPagoEntregadoMapper {
    public OrdenPagoEntregado toDomain(OrdenPagoEntregadoEntity entity) {
        if (entity == null) return null;
        return OrdenPagoEntregado.builder().ordenPagoId(entity.getOrdenPagoId())
                .entregado(entity.getEntregado()).build();
    }
}
