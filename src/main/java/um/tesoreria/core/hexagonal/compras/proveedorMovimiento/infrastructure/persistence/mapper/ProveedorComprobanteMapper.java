package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorComprobanteEntity;

@Component
public class ProveedorComprobanteMapper {
    public ProveedorComprobante toDomain(ProveedorComprobanteEntity entity) {
        if (entity == null) return null;
        return ProveedorComprobante.builder()
                .proveedorComprobanteId(entity.getProveedorComprobanteId())
                .proveedorMovimientoIdOrdenPago(entity.getProveedorMovimientoIdOrdenPago())
                .proveedorMovimientoIdComprobante(entity.getProveedorMovimientoIdComprobante())
                .importe(entity.getImporte())
                .trazaContable(entity.getTrazaContable())
                .build();
    }

    public ProveedorComprobanteEntity toEntity(ProveedorComprobante domain) {
        if (domain == null) return null;
        return ProveedorComprobanteEntity.builder()
                .proveedorComprobanteId(domain.getProveedorComprobanteId())
                .proveedorMovimientoIdOrdenPago(domain.getProveedorMovimientoIdOrdenPago())
                .proveedorMovimientoIdComprobante(domain.getProveedorMovimientoIdComprobante())
                .importe(domain.getImporte())
                .trazaContable(domain.getTrazaContable())
                .build();
    }
}
