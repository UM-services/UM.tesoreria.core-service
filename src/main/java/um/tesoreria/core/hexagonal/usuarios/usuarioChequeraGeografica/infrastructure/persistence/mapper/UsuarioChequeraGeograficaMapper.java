package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.persistence.entity.UsuarioChequeraGeograficaEntity;

@Component
public class UsuarioChequeraGeograficaMapper {

    public UsuarioChequeraGeografica toDomain(UsuarioChequeraGeograficaEntity entity) {
        if (entity == null) return null;
        return UsuarioChequeraGeografica.builder()
                .usuarioChequeraGeograficaId(entity.getUsuarioChequeraGeograficaId())
                .userId(entity.getUserId())
                .geograficaId(entity.getGeograficaId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public UsuarioChequeraGeograficaEntity toEntity(UsuarioChequeraGeografica domain) {
        if (domain == null) return null;
        return UsuarioChequeraGeograficaEntity.builder()
                .usuarioChequeraGeograficaId(domain.getUsuarioChequeraGeograficaId())
                .userId(domain.getUserId())
                .geograficaId(domain.getGeograficaId())
                .build();
    }
}
