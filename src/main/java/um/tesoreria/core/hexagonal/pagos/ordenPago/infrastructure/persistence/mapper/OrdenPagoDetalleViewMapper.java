package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoDetalleViewEntity;

@Component
public class OrdenPagoDetalleViewMapper {

    public OrdenPagoDetalleView toDomain(OrdenPagoDetalleViewEntity entity) {
        if (entity == null) return null;
        return OrdenPagoDetalleView.builder()
                .id(entity.getId())
                .ordenPagoDetalle(entity.getOrdenPagoDetalle())
                .build();
    }

}
