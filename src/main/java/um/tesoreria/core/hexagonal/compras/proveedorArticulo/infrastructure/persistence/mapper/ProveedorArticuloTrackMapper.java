package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticuloTrack;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.entity.ProveedorArticuloTrackEntity;

import java.math.BigDecimal;

@Component
public class ProveedorArticuloTrackMapper {

    public ProveedorArticuloTrackEntity toEntity(ProveedorArticuloTrack domain) {
        if (domain == null) return null;
        return ProveedorArticuloTrackEntity.builder()
                .proveedorArticuloTrackId(domain.getProveedorArticuloTrackId())
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .proveedorArticuloId(domain.getProveedorArticuloId())
                .trackId(domain.getTrackId())
                .importe(domain.getImporte() == null ? BigDecimal.ZERO : domain.getImporte())
                .build();
    }

    public ProveedorArticuloTrack toDomain(ProveedorArticuloTrackEntity entity) {
        if (entity == null) return null;
        return ProveedorArticuloTrack.builder()
                .proveedorArticuloTrackId(entity.getProveedorArticuloTrackId())
                .proveedorMovimientoId(entity.getProveedorMovimientoId())
                .proveedorArticuloId(entity.getProveedorArticuloId())
                .trackId(entity.getTrackId())
                .importe(entity.getImporte() == null ? BigDecimal.ZERO : entity.getImporte())
                .build();
    }
}
