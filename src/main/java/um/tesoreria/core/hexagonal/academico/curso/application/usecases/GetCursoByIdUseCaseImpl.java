package um.tesoreria.core.hexagonal.academico.curso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.in.GetCursoByIdUseCase;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.out.CursoRepository;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetCursoByIdUseCaseImpl implements GetCursoByIdUseCase {
    private final CursoRepository repository;

    @Override
    public Optional<Curso> getCursoById(Integer cursoId) {
        return repository.findByCursoId(cursoId);
    }
}
