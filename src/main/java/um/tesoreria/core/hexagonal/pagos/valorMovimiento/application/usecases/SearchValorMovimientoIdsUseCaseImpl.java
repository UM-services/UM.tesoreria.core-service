package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.SearchValorMovimientoIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorMovimientoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SearchValorMovimientoIdsUseCaseImpl implements SearchValorMovimientoIdsUseCase {

    private final ValorMovimientoRepository valorMovimientoRepository;

    @Override
    public List<Long> searchIds(Request request) {
        if (request == null || request.valorMovimientoIds() == null || request.valorMovimientoIds().isEmpty()) {
            return List.of();
        }
        return valorMovimientoRepository.findIds(
                request.valorMovimientoIds(), request.numero(), request.nombreTitular());
    }
}
