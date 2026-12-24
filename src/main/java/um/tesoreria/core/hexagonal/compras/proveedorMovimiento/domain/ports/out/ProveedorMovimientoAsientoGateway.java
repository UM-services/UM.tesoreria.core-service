package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoAsientoCuenta;

import java.time.OffsetDateTime;
import java.util.List;

public interface ProveedorMovimientoAsientoGateway {

    List<MovimientoAsientoCuenta> findMovimientosByProveedorMovimientoId(Long proveedorMovimientoId);

    List<MovimientoAsientoCuenta> findMovimientosByAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                                                           int itemDesde, int tipo);

}
