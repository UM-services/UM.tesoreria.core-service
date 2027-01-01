package um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;

import java.math.BigDecimal;
import java.util.List;

public interface GetCuentasByNumeroCuentaInUseCase {
    List<Cuenta> findAllByNumeroCuentaIn(List<BigDecimal> numerosCuenta);
}
