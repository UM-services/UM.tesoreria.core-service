package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientoByNumeroUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetValorMovimientoByNumeroUseCaseImpl implements GetValorMovimientoByNumeroUseCase {

    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public Optional<ValorMovimiento> getValorMovimientoByNumero(Integer valorId, Long numero) {
        return valorMovimientoRepository.findFirstByValorIdAndNumero(valorId, numero);
    }
}
