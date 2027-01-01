package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.persistence.entity.UsuarioChequeraClaseChequeraEntity;

@Component
public class UsuarioChequeraClaseChequeraMapper {

    public UsuarioChequeraClaseChequera toDomain(UsuarioChequeraClaseChequeraEntity entity) {
        if (entity == null) return null;
        return UsuarioChequeraClaseChequera.builder()
                .usuarioChequeraClaseChequeraId(entity.getUsuarioChequeraClaseChequeraId())
                .userId(entity.getUserId())
                .claseChequeraId(entity.getClaseChequeraId())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public UsuarioChequeraClaseChequeraEntity toEntity(UsuarioChequeraClaseChequera domain) {
        if (domain == null) return null;
        return UsuarioChequeraClaseChequeraEntity.builder()
                .usuarioChequeraClaseChequeraId(domain.getUsuarioChequeraClaseChequeraId())
                .userId(domain.getUserId())
                .claseChequeraId(domain.getClaseChequeraId())
                .build();
    }
}
