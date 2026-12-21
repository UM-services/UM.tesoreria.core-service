package um.tesoreria.core.hexagonal.contable.cuenta.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out.CuentaRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetCuentasByNumeroCuentaInUseCaseImpl implements GetCuentasByNumeroCuentaInUseCase {

    private final CuentaRepository cuentaRepository;

    @Override
    public List<Cuenta> findAllByNumeroCuentaIn(List<BigDecimal> numerosCuenta) {
        return cuentaRepository.findAllByNumeroCuentaIn(numerosCuenta);
    }
}
