package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipoLectivo;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.entity.ArancelTipoLectivoEntity;

@Component
public class ArancelTipoLectivoMapper {

    public ArancelTipoLectivo toDomainModel(ArancelTipoLectivoEntity entity) {
        if (entity == null) return null;
        return ArancelTipoLectivo.builder()
                .unified(entity.getUnified())
                .arancelTipoId(entity.getArancelTipoId())
                .descripcion(entity.getDescripcion())
                .lectivoId(entity.getLectivoId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

}
