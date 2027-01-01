package um.tesoreria.core.hexagonal.compras.articulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloCuentaByNumeroUseCase;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.out.ArticuloCuentaGateway;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetArticuloCuentaByNumeroUseCaseImpl implements GetArticuloCuentaByNumeroUseCase {

    private final ArticuloCuentaGateway articuloCuentaGateway;

    @Override
    public Optional<ArticuloCuenta> findByNumeroCuenta(BigDecimal numeroCuenta) {
        return articuloCuentaGateway.findByNumeroCuenta(numeroCuenta);
    }
}
