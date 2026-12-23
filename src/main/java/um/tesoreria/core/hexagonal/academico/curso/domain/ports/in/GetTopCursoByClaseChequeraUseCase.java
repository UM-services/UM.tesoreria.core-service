package um.tesoreria.core.hexagonal.academico.curso.domain.ports.in;

import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.Optional;

public interface GetTopCursoByClaseChequeraUseCase {
    Optional<Curso> getTopCursoByClaseChequera(Integer claseChequeraId);
}
