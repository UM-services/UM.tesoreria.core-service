package um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.entity.NotificacionExamenEntity;

import java.util.List;

@Repository
public interface JpaNotificacionExamenRepository extends JpaRepository<NotificacionExamenEntity, Long> {

    List<NotificacionExamenEntity> findAllByFacultadId(Integer facultadId);

}
