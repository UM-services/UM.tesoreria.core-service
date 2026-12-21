package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.persistence.entity.UsuarioChequeraFacultadEntity;

@Component
public class UsuarioChequeraFacultadMapper {

    public UsuarioChequeraFacultad toDomain(UsuarioChequeraFacultadEntity entity) {
        if (entity == null) return null;
        return UsuarioChequeraFacultad.builder()
                .usuarioChequeraFacultadId(entity.getUsuarioChequeraFacultadId())
                .userId(entity.getUserId())
                .facultadId(entity.getFacultadId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public UsuarioChequeraFacultadEntity toEntity(UsuarioChequeraFacultad domain) {
        if (domain == null) return null;
        return UsuarioChequeraFacultadEntity.builder()
                .usuarioChequeraFacultadId(domain.getUsuarioChequeraFacultadId())
                .userId(domain.getUserId())
                .facultadId(domain.getFacultadId())
                .build();
    }
}
