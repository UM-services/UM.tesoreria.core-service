package um.tesoreria.core.hexagonal.cobranza.debitoTipo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.in.GetDebitoTipoByIdUseCase;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.out.DebitoTipoRepository;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetDebitoTipoByIdUseCaseImpl implements GetDebitoTipoByIdUseCase {
    private final DebitoTipoRepository repository;

    @Override
    public Optional<DebitoTipo> getDebitoTipoById(Integer debitoTipoId) {
        return repository.findById(debitoTipoId);
    }
}
