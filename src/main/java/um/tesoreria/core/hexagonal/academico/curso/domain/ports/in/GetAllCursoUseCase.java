package um.tesoreria.core.hexagonal.academico.curso.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.List;

public interface GetAllCursoUseCase {
    List<Curso> getAllCurso();
}
