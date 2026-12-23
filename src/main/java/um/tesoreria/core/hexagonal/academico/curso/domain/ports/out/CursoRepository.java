package um.tesoreria.core.hexagonal.academico.curso.domain.ports.out;

import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import java.util.List;
import java.util.Optional;

public interface CursoRepository {

    List<Curso> findAll();
    Optional<Curso> findByCursoId(Integer cursoId);
    Optional<Curso> findTopByClaseChequeraId(Integer claseChequeraId);

}
