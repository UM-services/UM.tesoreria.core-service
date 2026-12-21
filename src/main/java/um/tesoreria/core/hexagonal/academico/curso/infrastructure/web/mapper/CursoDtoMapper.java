package um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.dto.CursoResponse;

@Component
public class CursoDtoMapper {

    public CursoResponse toResponse(Curso domain) {
        if (domain == null) return null;
        return CursoResponse.builder()
                .cursoId(domain.getCursoId())
                .nombre(domain.getNombre())
                .claseChequeraId(domain.getClaseChequeraId())
                .build();
    }
}
