package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.persistence.entity.LectivoTotalEntity;

@Component
public class LectivoTotalMapper {

    public LectivoTotal toDomain(LectivoTotalEntity entity) {
        return LectivoTotal.builder().lectivoTotalId(entity.getLectivoTotalId())
                .facultadId(entity.getFacultadId()).lectivoId(entity.getLectivoId())
                .tipoChequeraId(entity.getTipoChequeraId()).productoId(entity.getProductoId())
                .total(entity.getTotal()).created(entity.getCreated()).updated(entity.getUpdated()).build();
    }

}
