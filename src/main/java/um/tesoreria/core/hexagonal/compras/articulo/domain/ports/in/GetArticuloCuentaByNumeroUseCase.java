package um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;

import java.math.BigDecimal;
import java.util.Optional;

public interface GetArticuloCuentaByNumeroUseCase {

    Optional<ArticuloCuenta> findByNumeroCuenta(BigDecimal numeroCuenta);
}
