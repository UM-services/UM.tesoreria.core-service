package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByBancoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetValorMovimientoByBancoUseCaseImpl implements GetValorMovimientoByBancoUseCase {

    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public Optional<ValorMovimiento> getValorMovimientoByBanco(Integer valorId, Long numero, Long bancariaId) {
        return valorMovimientoRepository.findFirstByValorIdAndNumeroAndBancariaIdOrigen(valorId, numero, bancariaId);
    }
}
