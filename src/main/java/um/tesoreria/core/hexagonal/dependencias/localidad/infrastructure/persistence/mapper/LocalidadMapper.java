package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.persistence.entity.LocalidadEntity;

@Component
public class LocalidadMapper {

    public Localidad toDomain(LocalidadEntity entity) {
        if (entity == null) {
            return null;
        }
        return Localidad.builder()
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .provinciaId(entity.getProvinciaId())
                .localidadId(entity.getLocalidadId())
                .nombre(entity.getNombre())
                .build();
    }

    public LocalidadEntity toEntity(Localidad domain) {
        if (domain == null) {
            return null;
        }
        LocalidadEntity entity = new LocalidadEntity();
        entity.setUniqueId(domain.getUniqueId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setProvinciaId(domain.getProvinciaId());
        entity.setLocalidadId(domain.getLocalidadId());
        entity.setNombre(domain.getNombre());
        return entity;
    }
}
