package um.tesoreria.core.hexagonal.academico.curso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.in.GetTopCursoByClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.out.CursoRepository;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetTopCursoByClaseChequeraUseCaseImpl implements GetTopCursoByClaseChequeraUseCase {
    private final CursoRepository repository;

    @Override
    public Optional<Curso> getTopCursoByClaseChequera(Integer claseChequeraId) {
        return repository.findTopByClaseChequeraId(claseChequeraId);
    }
}
