package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.EntregaAsiento;

import java.util.List;

public interface CuentaMovimientoEntregaGateway {

    List<EntregaAsiento> findAllDetalleByProveedorMovimientoId(Long proveedorMovimientoId, Boolean soloActivas);

    List<EntregaAsiento> findAllDetalleByProveedorMovimientoIds(List<Long> proveedorMovimientoIds, Boolean soloActivas);
}
