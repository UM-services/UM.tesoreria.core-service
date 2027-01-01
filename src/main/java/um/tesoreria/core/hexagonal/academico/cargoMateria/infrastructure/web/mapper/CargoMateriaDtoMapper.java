package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model.CargoMateria;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.dto.CargoMateriaResponse;

@Component
public class CargoMateriaDtoMapper {

    public CargoMateriaResponse toResponse(CargoMateria domain) {
        if (domain == null) return null;
        return CargoMateriaResponse.builder()
                .cargomateriaId(domain.getCargomateriaId())
                .nombre(domain.getNombre())
                .precedencia(domain.getPrecedencia())
                .build();
    }
}
