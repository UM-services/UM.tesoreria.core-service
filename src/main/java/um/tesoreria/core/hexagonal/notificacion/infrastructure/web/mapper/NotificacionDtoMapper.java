package um.tesoreria.core.hexagonal.notificacion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.notificacion.domain.model.PersonaSuspendidoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.web.dto.PersonaSuspendidoNotificacionRequest;

@Component
public class NotificacionDtoMapper {

    public PersonaSuspendidoNotificacion toDomain(PersonaSuspendidoNotificacionRequest request) {
        return PersonaSuspendidoNotificacion.builder()
                .personaSuspendidoId(request.personaSuspendidoId())
                .personaId(request.personaId())
                .documentoId(request.documentoId())
                .facultadId(request.facultadId())
                .geograficaId(request.geograficaId())
                .notificado(request.notificado())
                .build();
    }

}
