package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByContableUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetValorMovimientoByContableUseCaseImpl implements GetValorMovimientoByContableUseCase {

    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public Optional<ValorMovimiento> getValorMovimientoByContable(OffsetDateTime fechaContable, Integer ordenContable) {
        return valorMovimientoRepository.findFirstByFechaContableAndOrdenContable(fechaContable, ordenContable);
    }
}
