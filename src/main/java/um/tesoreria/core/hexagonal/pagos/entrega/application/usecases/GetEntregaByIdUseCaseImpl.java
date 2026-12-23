package um.tesoreria.core.hexagonal.pagos.entrega.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in.GetEntregaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out.EntregaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetEntregaByIdUseCaseImpl implements GetEntregaByIdUseCase {

    private final EntregaRepository entregaRepository;

    @Override
    public Optional<Entrega> getEntregaById(Long entregaId) {
        return entregaRepository.findById(entregaId);
    }
}
