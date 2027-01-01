package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.DeleteValorMovimientoUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteValorMovimientoUseCaseImpl implements DeleteValorMovimientoUseCase {

    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public void deleteByValorMovimientoId(Long valorMovimientoId) {
        valorMovimientoRepository.deleteByValorMovimientoId(valorMovimientoId);
    }

    @Override
    public void deleteAllByValorMovimientoIdIn(List<Long> valorMovimientoIds) {
        valorMovimientoRepository.deleteAllByValorMovimientoIdIn(valorMovimientoIds);
    }
}
