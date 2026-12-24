package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoEntity;

@Component
public class CuentaMovimientoMapper {

    public CuentaMovimiento toDomainModel(CuentaMovimientoEntity entity) {
        if (entity == null) return null;
        return CuentaMovimiento.builder()
                .cuentaMovimientoId(entity.getCuentaMovimientoId())
                .fechaContable(entity.getFechaContable())
                .ordenContable(entity.getOrdenContable())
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
                .trackId(entity.getTrackId())
                .build();
    }

    public CuentaMovimientoEntity toEntity(CuentaMovimiento domain) {
        if (domain == null) return null;
        CuentaMovimientoEntity.CuentaMovimientoEntityBuilder builder = CuentaMovimientoEntity.builder()
                .cuentaMovimientoId(domain.getCuentaMovimientoId())
                .fechaContable(domain.getFechaContable())
                .numeroCuenta(domain.getNumeroCuenta())
                .comprobanteId(domain.getComprobanteId())
                .proveedorId(domain.getProveedorId())
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .proveedorMovimientoIdOrdenPago(domain.getProveedorMovimientoIdOrdenPago())
                .trackId(domain.getTrackId());

        if (domain.getOrdenContable() != null) builder.ordenContable(domain.getOrdenContable());
        if (domain.getItem() != null) builder.item(domain.getItem());
        if (domain.getDebita() != null) builder.debita(domain.getDebita());
        if (domain.getConcepto() != null) builder.concepto(domain.getConcepto());
        if (domain.getImporte() != null) builder.importe(domain.getImporte());
        if (domain.getNumeroAnulado() != null) builder.numeroAnulado(domain.getNumeroAnulado());
        if (domain.getVersion() != null) builder.version(domain.getVersion());
        if (domain.getApertura() != null) builder.apertura(domain.getApertura());

        return builder.build();
    }
}
