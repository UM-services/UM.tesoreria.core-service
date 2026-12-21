package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimientoAsiento;

import java.util.List;

public interface CuentaMovimientoAsientoRepository {
    List<CuentaMovimientoAsiento> findAllByAsientoIn(List<String> asientos);
}
