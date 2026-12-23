package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.CarreraKey;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.entity.CarreraKeyEntity;

@Component
public class CarreraKeyMapper {

    public CarreraKey toDomain(CarreraKeyEntity entity) {
        if (entity == null) {
            return null;
        }
        return CarreraKey.builder()
                .unified(entity.getUnified())
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .planId(entity.getPlanId())
                .carreraId(entity.getCarreraId())
                .nombre(entity.getNombre())
                .iniciales(entity.getIniciales())
                .titulo(entity.getTitulo())
                .chequeraunica(entity.getChequeraunica())
                .build();
    }
}
