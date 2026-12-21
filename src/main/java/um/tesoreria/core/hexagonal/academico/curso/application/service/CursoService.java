package um.tesoreria.core.hexagonal.academico.curso.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.academico.curso.application.exception.CursoException;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.in.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final GetAllCursoUseCase getAllCursoUseCase;
    private final GetCursoByIdUseCase getCursoByIdUseCase;
    private final GetTopCursoByClaseChequeraUseCase getTopCursoByClaseChequeraUseCase;

    public List<Curso> findAll() {
        return getAllCursoUseCase.getAllCurso();
    }

    public Curso findByCursoId(Integer cursoId) {
        return getCursoByIdUseCase.getCursoById(cursoId).orElseThrow(() -> new CursoException(cursoId));
    }

    public Curso findTopByClaseChequera(Integer claseChequeraId) {
        return getTopCursoByClaseChequeraUseCase.getTopCursoByClaseChequera(claseChequeraId)
                .orElseThrow(() -> new CursoException(claseChequeraId));
    }
}
