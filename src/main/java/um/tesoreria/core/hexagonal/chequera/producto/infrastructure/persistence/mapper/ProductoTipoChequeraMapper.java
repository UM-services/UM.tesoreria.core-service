package um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.entity.ProductoTipoChequeraEntity;

@Component
public class ProductoTipoChequeraMapper {

    public ProductoTipoChequera toDomainModel(ProductoTipoChequeraEntity entity) {
        if (entity == null) return null;
        return ProductoTipoChequera.builder()
                .lectivototalId(entity.getLectivototalId())
                .productoId(entity.getProductoId())
                .nombre(entity.getNombre())
                .facultadId(entity.getFacultadId())
                .lectivoId(entity.getLectivoId())
                .tipochequeraId(entity.getTipochequeraId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

}
