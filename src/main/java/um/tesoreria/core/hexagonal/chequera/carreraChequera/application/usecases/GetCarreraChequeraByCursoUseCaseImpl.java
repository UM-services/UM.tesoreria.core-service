package um.tesoreria.core.hexagonal.chequera.carreraChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.GetCarreraChequeraByCursoUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.out.CarreraChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetCarreraChequeraByCursoUseCaseImpl implements GetCarreraChequeraByCursoUseCase {
    private final CarreraChequeraRepository repository;

    @Override
    public List<CarreraChequera> getCarreraChequeraByCurso(Integer facultadId, Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso) {
        return repository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(facultadId, lectivoId, geograficaId, claseChequeraId, curso);
    }
}
