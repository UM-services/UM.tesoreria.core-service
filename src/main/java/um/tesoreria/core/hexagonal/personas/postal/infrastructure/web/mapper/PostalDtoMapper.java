package um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.postal.domain.model.Postal;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.dto.PostalResponse;

@Component
public class PostalDtoMapper {

    public PostalResponse toResponse(Postal domain) {
        return new PostalResponse(domain.getCodigopostal(), domain.getDistrito(), domain.getLocalidad(),
                domain.getProvincia(), domain.getCreated(), domain.getUpdated());
    }

}
