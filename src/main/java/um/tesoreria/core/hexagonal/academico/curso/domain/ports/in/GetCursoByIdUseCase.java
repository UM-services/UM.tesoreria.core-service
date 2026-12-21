package um.tesoreria.core.hexagonal.academico.curso.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.Optional;

public interface GetCursoByIdUseCase {
    Optional<Curso> getCursoById(Integer cursoId);
}
