package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.infrastructure.persistence.entity.FacultadGrupoEntity;

@Component
public class FacultadGrupoMapper {

    public FacultadGrupo toDomain(FacultadGrupoEntity entity) {
        if (entity == null) return null;
        return FacultadGrupo.builder()
                .facultadGrupoId(entity.getFacultadGrupoId())
                .facultadId(entity.getFacultadId())
                .grupo(entity.getGrupo())
                .build();
    }

    public FacultadGrupoEntity toEntity(FacultadGrupo domain) {
        if (domain == null) return null;
        FacultadGrupoEntity entity = new FacultadGrupoEntity();
        entity.setFacultadGrupoId(domain.getFacultadGrupoId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setGrupo(domain.getGrupo());
        return entity;
    }
}
