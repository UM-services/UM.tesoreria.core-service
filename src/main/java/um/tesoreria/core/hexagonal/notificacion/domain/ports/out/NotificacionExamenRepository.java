package um.tesoreria.core.hexagonal.notificacion.domain.ports.out;

import um.tesoreria.core.hexagonal.notificacion.domain.model.NotificacionExamen;

import java.util.List;

public interface NotificacionExamenRepository {

    List<NotificacionExamen> findAllByFacultadId(Integer facultadId);

}
