package um.tesoreria.core.hexagonal.academico.carrera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraKeysByFacultadIdUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarreraKeyService {

    private final GetCarreraKeysByFacultadIdUseCase getCarreraKeysByFacultadIdUseCase;

    public List<CarreraKey> findAllByFacultadId(Integer facultadId) {
        return getCarreraKeysByFacultadIdUseCase.getByFacultadId(facultadId);
    }
}
