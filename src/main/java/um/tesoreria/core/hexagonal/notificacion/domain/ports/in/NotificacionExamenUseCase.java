package um.tesoreria.core.hexagonal.notificacion.domain.ports.in;

import um.tesoreria.core.hexagonal.notificacion.domain.model.NotificacionExamen;

import java.util.List;

public interface NotificacionExamenUseCase {

    List<NotificacionExamen> findAllByFacultadId(Integer facultadId);

}
