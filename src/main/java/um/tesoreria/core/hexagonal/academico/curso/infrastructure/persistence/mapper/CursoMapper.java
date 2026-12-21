package um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.curso.domain.model.Curso;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.persistence.entity.CursoEntity;

@Component
public class CursoMapper {

    public Curso toDomain(CursoEntity entity) {
        if (entity == null) return null;
        return Curso.builder()
                .cursoId(entity.getCursoId())
                .nombre(entity.getNombre())
                .claseChequeraId(entity.getClaseChequeraId())
                .build();
    }

    public CursoEntity toEntity(Curso domain) {
        if (domain == null) return null;
        CursoEntity entity = new CursoEntity();
        entity.setCursoId(domain.getCursoId());
        entity.setNombre(domain.getNombre());
        entity.setClaseChequeraId(domain.getClaseChequeraId());
        return entity;
    }
}
