package um.tesoreria.core.hexagonal.chequera.carreraChequera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.application.exception.CarreraChequeraException;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CarreraChequeraService {

    private final GetCarreraChequeraByCursoUseCase getCarreraChequeraByCursoUseCase;
    private final GetCarreraChequeraByUniqueUseCase getCarreraChequeraByUniqueUseCase;
    private final CreateCarreraChequeraUseCase createCarreraChequeraUseCase;
    private final UpdateCarreraChequeraUseCase updateCarreraChequeraUseCase;

    public List<CarreraChequera> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(Integer facultadId,
            Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso) {
        return getCarreraChequeraByCursoUseCase.getCarreraChequeraByCurso(
                facultadId, lectivoId, geograficaId, claseChequeraId, curso);
    }

    public CarreraChequera findByUnique(Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId,
            Integer claseChequeraId, Integer curso, Integer geograficaId) {
        return getCarreraChequeraByUniqueUseCase.getCarreraChequeraByUnique(
                        facultadId, lectivoId, planId, carreraId, claseChequeraId, curso, geograficaId)
                .orElseThrow(() -> new CarreraChequeraException(facultadId, lectivoId, planId, carreraId, curso,
                        geograficaId));
    }

    public CarreraChequera add(CarreraChequera carreraChequera) {
        return createCarreraChequeraUseCase.createCarreraChequera(carreraChequera);
    }

    public CarreraChequera update(CarreraChequera newCarreraChequera, Long carreraChequeraId) {
        return updateCarreraChequeraUseCase.updateCarreraChequera(newCarreraChequera, carreraChequeraId)
                .orElseThrow(() -> new CarreraChequeraException(carreraChequeraId));
    }
}
