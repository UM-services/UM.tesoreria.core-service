package um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.notificacion.domain.model.NotificacionExamen;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.out.NotificacionExamenRepository;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.mapper.NotificacionExamenMapper;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.persistence.repository.JpaNotificacionExamenRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaNotificacionExamenRepositoryAdapter implements NotificacionExamenRepository {

    private final JpaNotificacionExamenRepository jpaRepository;
    private final NotificacionExamenMapper mapper;

    @Override
    public List<NotificacionExamen> findAllByFacultadId(Integer facultadId) {
        return jpaRepository.findAllByFacultadId(facultadId).stream().map(mapper::toDomain).toList();
    }

}
