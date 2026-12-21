package um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.model.TipoImpresion;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.infrastructure.persistence.entity.TipoImpresionEntity;

@Component
public class TipoImpresionMapper {

    public TipoImpresion toDomain(TipoImpresionEntity entity) {
        return TipoImpresion.builder().tipoImpresionId(entity.getTipoImpresionId()).nombre(entity.getNombre()).build();
    }

}
