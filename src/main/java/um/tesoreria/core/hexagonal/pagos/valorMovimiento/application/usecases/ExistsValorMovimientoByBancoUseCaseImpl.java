package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.ExistsValorMovimientoByBancoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

@Component
@RequiredArgsConstructor
public class ExistsValorMovimientoByBancoUseCaseImpl implements ExistsValorMovimientoByBancoUseCase {

    private final ValorMovimientoRepository repository;

    @Override
    public boolean existsByBanco(Integer valorId, Long numero, Long bancariaIdOrigen) {
        return repository.existsByValorIdAndNumeroAndBancariaIdOrigen(valorId, numero, bancariaIdOrigen);
    }
}
