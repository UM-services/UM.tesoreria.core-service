package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.dto.PersonaSuspendidoRequest;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.web.dto.PersonaSuspendidoResponse;

@Component
public class PersonaSuspendidoDtoMapper {

    public PersonaSuspendido toDomain(PersonaSuspendidoRequest request) {
        return PersonaSuspendido.builder()
                .personaSuspendidoId(request.personaSuspendidoId())
                .personaId(request.personaId())
                .documentoId(request.documentoId())
                .facultadId(request.facultadId())
                .geograficaId(request.geograficaId())
                .notificado(request.notificado())
                .build();
    }

    public PersonaSuspendidoResponse toResponse(PersonaSuspendido domain) {
        return new PersonaSuspendidoResponse(domain.getPersonaSuspendidoId(), domain.getPersonaId(),
                domain.getDocumentoId(), domain.getFacultadId(), domain.getGeograficaId(),
                domain.getNotificado(), domain.getCreated(), domain.getUpdated());
    }

}
