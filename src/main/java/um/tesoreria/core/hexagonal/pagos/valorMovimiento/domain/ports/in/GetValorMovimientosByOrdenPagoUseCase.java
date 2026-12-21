package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;

import java.util.List;

public interface GetValorMovimientosByOrdenPagoUseCase {

    List<ValorMovimiento> getValorMovimientosByOrdenPago(Long proveedorMovimientoId);
}
