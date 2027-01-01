package um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.notificacion.domain.model.NotificacionExamen;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.entity.NotificacionExamenEntity;

@Component
public class NotificacionExamenMapper {

    public NotificacionExamen toDomain(NotificacionExamenEntity entity) {
        return NotificacionExamen.builder()
                .notificacionexamenId(entity.getNotificacionexamenId())
                .facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId())
                .email(entity.getEmail())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

}
