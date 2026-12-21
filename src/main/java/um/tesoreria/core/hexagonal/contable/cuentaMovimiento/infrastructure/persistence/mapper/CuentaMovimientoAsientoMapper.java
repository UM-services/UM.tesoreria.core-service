package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimientoAsiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoAsientoEntity;

@Component
public class CuentaMovimientoAsientoMapper {
    public CuentaMovimientoAsiento toDomain(CuentaMovimientoAsientoEntity entity) {
        if (entity == null) return null;
        return CuentaMovimientoAsiento.builder()
                .cuentaMovimientoId(entity.getCuentaMovimientoId())
                .fechaContable(entity.getFechaContable())
                .ordenContable(entity.getOrdenContable())
                .asiento(entity.getAsiento())
                .item(entity.getItem())
                .numeroCuenta(entity.getNumeroCuenta())
                .debita(entity.getDebita())
                .comprobanteId(entity.getComprobanteId())
                .concepto(entity.getConcepto())
                .importe(entity.getImporte())
                .proveedorId(entity.getProveedorId())
                .numeroAnulado(entity.getNumeroAnulado())
                .version(entity.getVersion())
                .proveedorMovimientoId(entity.getProveedorMovimientoId())
                .proveedorMovimientoIdOrdenPago(entity.getProveedorMovimientoIdOrdenPago())
                .apertura(entity.getApertura())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }
}
