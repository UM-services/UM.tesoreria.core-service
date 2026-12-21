package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.persistence.entity.ProvinciaEntity;

@Component
public class ProvinciaMapper {

    public Provincia toDomain(ProvinciaEntity entity) {
        if (entity == null) {
            return null;
        }
        return Provincia.builder()
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .provinciaId(entity.getProvinciaId())
                .nombre(entity.getNombre())
                .codigosantander(entity.getCodigosantander())
                .build();
    }

    public ProvinciaEntity toEntity(Provincia domain) {
        if (domain == null) {
            return null;
        }
        ProvinciaEntity entity = new ProvinciaEntity();
        entity.setUniqueId(domain.getUniqueId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setProvinciaId(domain.getProvinciaId());
        entity.setNombre(domain.getNombre());
        entity.setCodigosantander(domain.getCodigosantander());
        return entity;
    }
}
