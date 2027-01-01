package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetMaxOrdenContableValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class GetMaxOrdenContableValorMovimientoUseCaseImpl implements GetMaxOrdenContableValorMovimientoUseCase {

    private final ValorMovimientoRepository repository;

    @Override
    public int maxOrdenContable(OffsetDateTime fechaContable) {
        return repository.findMaxOrdenContableByFecha(fechaContable).orElse(0);
    }
}
