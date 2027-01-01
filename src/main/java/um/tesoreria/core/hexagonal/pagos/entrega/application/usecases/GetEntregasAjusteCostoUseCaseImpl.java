package um.tesoreria.core.hexagonal.pagos.entrega.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregasAjusteCostoUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaDetalleRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetEntregasAjusteCostoUseCaseImpl implements GetEntregasAjusteCostoUseCase {

    private final EntregaDetalleRepository repository;

    @Override
    public List<EntregaAjusteCosto> getEntregasAjusteCosto(OffsetDateTime fechaContableDesde) {
        return repository.findAjusteCostoByFechaContableGreaterThanEqual(fechaContableDesde);
    }

}
