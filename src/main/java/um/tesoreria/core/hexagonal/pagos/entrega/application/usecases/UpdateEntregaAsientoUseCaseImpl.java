package um.tesoreria.core.hexagonal.pagos.entrega.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.application.exception.EntregaException;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.UpdateEntregaAsientoUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaRepository;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class UpdateEntregaAsientoUseCaseImpl implements UpdateEntregaAsientoUseCase {

    private final EntregaRepository entregaRepository;

    @Override
    public Entrega updateAsiento(Entrega entrega) {
        return entregaRepository.save(entrega);
    }

    @Override
    public Entrega updateAsiento(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable) {
        Entrega entrega = entregaRepository.findById(entregaId)
                .orElseThrow(() -> new EntregaException(entregaId));
        return entregaRepository.save(new Entrega(entrega.entregaId(), entrega.fecha(), entrega.ubicacionId(),
                entrega.recibe(), entrega.observacion(), fechaContable, ordenContable, entrega.anulada(),
                entrega.tipo(), entrega.trackId()));
    }
}
