package um.tesoreria.core.hexagonal.notificacion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.notificacion.domain.model.NotificacionExamen;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.in.NotificacionExamenUseCase;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.out.NotificacionExamenRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionExamenService implements NotificacionExamenUseCase {

    private final NotificacionExamenRepository repository;

    @Override
    public List<NotificacionExamen> findAllByFacultadId(Integer facultadId) {
        return repository.findAllByFacultadId(facultadId);
    }

}
