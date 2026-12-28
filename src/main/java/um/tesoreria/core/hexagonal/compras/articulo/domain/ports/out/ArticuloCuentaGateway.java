package um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ArticuloCuentaGateway {

    Optional<ArticuloCuenta> findByNumeroCuenta(BigDecimal numeroCuenta);

    Map<BigDecimal, ArticuloCuenta> findByNumerosCuenta(List<BigDecimal> numerosCuenta);
}
