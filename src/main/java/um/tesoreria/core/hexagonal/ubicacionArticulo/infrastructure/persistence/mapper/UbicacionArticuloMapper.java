package um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.persistence.entity.UbicacionArticuloEntity;

@Component
public class UbicacionArticuloMapper {

    public UbicacionArticulo toDomainModel(UbicacionArticuloEntity entity) {
        if (entity == null) return null;
        return UbicacionArticulo.builder()
                .ubicacionArticuloId(entity.getUbicacionArticuloId())
                .ubicacionId(entity.getUbicacionId())
                .articuloId(entity.getArticuloId())
                .numeroCuenta(entity.getNumeroCuenta())
                .build();
    }

    public UbicacionArticuloEntity toEntity(UbicacionArticulo domain) {
        if (domain == null) return null;
        UbicacionArticuloEntity entity = new UbicacionArticuloEntity();
        entity.setUbicacionArticuloId(domain.getUbicacionArticuloId());
        entity.setUbicacionId(domain.getUbicacionId());
        entity.setArticuloId(domain.getArticuloId());
        entity.setNumeroCuenta(domain.getNumeroCuenta());
        return entity;
    }
}
