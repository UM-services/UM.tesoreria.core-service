package um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model.PersonaSuspendido;
import um.tesoreria.core.hexagonal.personas.personaSuspendido.infrastructure.persistence.entity.PersonaSuspendidoEntity;

@Component
public class PersonaSuspendidoMapper {

    public PersonaSuspendido toDomain(PersonaSuspendidoEntity entity) {
        return PersonaSuspendido.builder()
                .personaSuspendidoId(entity.getPersonaSuspendidoId())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .notificado(entity.getNotificado())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public PersonaSuspendidoEntity toEntity(PersonaSuspendido domain) {
        return PersonaSuspendidoEntity.builder()
                .personaSuspendidoId(domain.getPersonaSuspendidoId())
                .personaId(domain.getPersonaId())
                .documentoId(domain.getDocumentoId())
                .facultadId(domain.getFacultadId())
                .geograficaId(domain.getGeograficaId())
                .notificado(domain.getNotificado())
                .build();
    }

}
