package um.tesoreria.core.hexagonal.academico.carrera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.academico.carrera.application.exception.CarreraException;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarreraService {

    private final GetAllCarreraUseCase getAllCarreraUseCase;
    private final GetCarreraByFacultadIdUseCase getCarreraByFacultadIdUseCase;
    private final GetCarreraByUniqueIdUseCase getCarreraByUniqueIdUseCase;
    private final GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase getCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase;
    private final CreateCarreraUseCase createCarreraUseCase;
    private final SaveAllCarreraUseCase saveAllCarreraUseCase;

    public List<Carrera> findAll() {
        return getAllCarreraUseCase.getAllCarrera();
    }

    public List<Carrera> findAllByFacultadId(Integer facultadId) {
        return getCarreraByFacultadIdUseCase.getCarreraByFacultadId(facultadId);
    }

    public Carrera findByUniqueId(Long uniqueId) {
        return getCarreraByUniqueIdUseCase.getCarreraByUniqueId(uniqueId)
                .orElseThrow(() -> new CarreraException(uniqueId));
    }

    public Carrera findByFacultadIdAndPlanIdAndCarreraId(Integer facultadId, Integer planId, Integer carreraId) {
        return getCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase
                .getCarreraByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId)
                .orElseThrow(() -> new CarreraException(facultadId, planId, carreraId));
    }

    public Carrera add(Carrera carrera) {
        return createCarreraUseCase.createCarrera(carrera);
    }

    public List<Carrera> saveAll(List<Carrera> carreras) {
        return saveAllCarreraUseCase.saveAllCarrera(carreras);
    }
}
