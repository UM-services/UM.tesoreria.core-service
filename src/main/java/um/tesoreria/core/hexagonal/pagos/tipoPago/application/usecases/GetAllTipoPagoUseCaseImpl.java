package um.tesoreria.core.hexagonal.pagos.tipoPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.out.TipoPagoRepository;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAllTipoPagoUseCaseImpl implements GetAllTipoPagoUseCase {
    private final TipoPagoRepository repository;

    @Override
    public List<TipoPago> getAllTipoPago() {
        return repository.findAll();
    }
}
