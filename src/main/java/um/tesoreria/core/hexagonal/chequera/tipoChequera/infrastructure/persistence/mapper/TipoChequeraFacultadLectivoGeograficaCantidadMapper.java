package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraFacultadLectivoGeograficaCantidadEntity;

@Component
public class TipoChequeraFacultadLectivoGeograficaCantidadMapper {

    public TipoChequeraFacultadLectivoGeograficaCantidad toDomain(TipoChequeraFacultadLectivoGeograficaCantidadEntity entity) {
        if (entity == null) return null;
        return TipoChequeraFacultadLectivoGeograficaCantidad.builder()
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .lectivoId(entity.getLectivoId())
                .geograficaId(entity.getGeograficaId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .nombre(entity.getNombre())
                .cantidad(entity.getCantidad())
                .build();
    }

}
