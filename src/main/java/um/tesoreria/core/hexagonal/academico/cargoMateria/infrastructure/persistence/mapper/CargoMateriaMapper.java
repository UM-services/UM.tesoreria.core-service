package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.persistence.entity.CargoMateriaEntity;

@Component
public class CargoMateriaMapper {

    public CargoMateria toDomain(CargoMateriaEntity entity) {
        if (entity == null) return null;
        return CargoMateria.builder()
                .cargomateriaId(entity.getCargomateriaId())
                .nombre(entity.getNombre())
                .precedencia(entity.getPrecedencia())
                .build();
    }

    public CargoMateriaEntity toEntity(CargoMateria domain) {
        if (domain == null) return null;
        CargoMateriaEntity entity = new CargoMateriaEntity();
        entity.setCargomateriaId(domain.getCargomateriaId());
        entity.setNombre(domain.getNombre());
        entity.setPrecedencia(domain.getPrecedencia());
        return entity;
    }
}
