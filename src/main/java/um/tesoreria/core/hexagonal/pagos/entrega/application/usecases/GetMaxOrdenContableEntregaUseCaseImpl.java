package um.tesoreria.core.hexagonal.pagos.entrega.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetMaxOrdenContableEntregaUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaRepository;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class GetMaxOrdenContableEntregaUseCaseImpl implements GetMaxOrdenContableEntregaUseCase {

    private final EntregaRepository repository;

    @Override
    public int maxOrdenContable(OffsetDateTime fechaContable) {
        return repository.findMaxOrdenContableByFecha(fechaContable).orElse(0);
    }
}
