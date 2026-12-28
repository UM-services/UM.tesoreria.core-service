package um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.persistence.entity.PostalEntity;

@Component
public class PostalMapper {

    public Postal toDomain(PostalEntity entity) {
        return Postal.builder()
                .codigopostal(entity.getCodigopostal())
                .distrito(entity.getDistrito())
                .localidad(entity.getLocalidad())
                .provincia(entity.getProvincia())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

}
