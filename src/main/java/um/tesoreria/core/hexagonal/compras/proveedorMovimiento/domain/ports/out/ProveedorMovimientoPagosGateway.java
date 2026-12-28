package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ValorAplicado;

import java.util.List;

public interface ProveedorMovimientoPagosGateway {

    List<PagoAplicado> findPagosByFactura(Long proveedorMovimientoIdFactura);

    List<ValorAplicado> findValoresByProveedorMovimientoId(Long proveedorMovimientoId);

}
