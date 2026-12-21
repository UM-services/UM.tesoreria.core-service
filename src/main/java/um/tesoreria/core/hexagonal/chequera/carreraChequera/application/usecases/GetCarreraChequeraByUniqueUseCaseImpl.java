package um.tesoreria.core.hexagonal.chequera.carreraChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.GetCarreraChequeraByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.out.CarreraChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetCarreraChequeraByUniqueUseCaseImpl implements GetCarreraChequeraByUniqueUseCase {
    private final CarreraChequeraRepository repository;

    @Override
    public Optional<CarreraChequera> getCarreraChequeraByUnique(Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId, Integer claseChequeraId, Integer curso, Integer geograficaId) {
        return repository.findByFacultadIdAndLectivoIdAndPlanIdAndCarreraIdAndClaseChequeraIdAndCursoAndGeograficaId(facultadId, lectivoId, planId, carreraId, claseChequeraId, curso, geograficaId);
    }
}
