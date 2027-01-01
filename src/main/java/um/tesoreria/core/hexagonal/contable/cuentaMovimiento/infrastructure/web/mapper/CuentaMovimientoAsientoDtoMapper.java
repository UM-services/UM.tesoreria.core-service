package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimientoAsiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.dto.CuentaMovimientoAsientoResponse;

@Component
public class CuentaMovimientoAsientoDtoMapper {
    public CuentaMovimientoAsientoResponse toResponse(CuentaMovimientoAsiento domain) {
        if (domain == null) return null;
        return CuentaMovimientoAsientoResponse.builder()
                .cuentaMovimientoId(domain.getCuentaMovimientoId())
                .fechaContable(domain.getFechaContable()).ordenContable(domain.getOrdenContable())
                .asiento(domain.getAsiento()).item(domain.getItem()).numeroCuenta(domain.getNumeroCuenta())
                .debita(domain.getDebita()).comprobanteId(domain.getComprobanteId())
                .concepto(domain.getConcepto()).importe(domain.getImporte())
                .proveedorId(domain.getProveedorId()).numeroAnulado(domain.getNumeroAnulado())
                .version(domain.getVersion()).proveedorMovimientoId(domain.getProveedorMovimientoId())
                .proveedorMovimientoIdOrdenPago(domain.getProveedorMovimientoIdOrdenPago())
                .apertura(domain.getApertura()).created(domain.getCreated()).updated(domain.getUpdated())
                .cuenta(domain.getCuenta()).proveedor(domain.getProveedor())
                .comprobante(domain.getComprobante()).proveedorMovimiento(domain.getProveedorMovimiento())
                .ordenPago(domain.getOrdenPago()).build();
    }
}
