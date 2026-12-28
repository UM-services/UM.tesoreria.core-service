package um.tesoreria.core.hexagonal.academico.curso.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.in.GetAllCursoUseCase;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.out.CursoRepository;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllCursoUseCaseImpl implements GetAllCursoUseCase {
    private final CursoRepository repository;

    @Override
    public List<Curso> getAllCurso() {
        return repository.findAll();
    }
}
