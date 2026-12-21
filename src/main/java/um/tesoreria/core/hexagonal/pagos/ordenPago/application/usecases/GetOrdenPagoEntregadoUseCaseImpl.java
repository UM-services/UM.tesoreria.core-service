package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoEntregadoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.GetOrdenPagoEntregadoUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoEntregadoRepository;

@Component
@RequiredArgsConstructor
public class GetOrdenPagoEntregadoUseCaseImpl implements GetOrdenPagoEntregadoUseCase {

    private final OrdenPagoEntregadoRepository repository;

    @Override
    public OrdenPagoEntregado findByOrdenPagoId(Long ordenPagoId) {
        return repository.findByOrdenPagoId(ordenPagoId)
                .orElseThrow(() -> new OrdenPagoEntregadoException(ordenPagoId));
    }
}
