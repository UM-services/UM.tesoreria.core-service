package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosFacturablesCandidatosUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.PagoFacturableCandidatoRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FindPagosFacturablesCandidatosUseCaseImpl implements FindPagosFacturablesCandidatosUseCase {

    private final PagoFacturableCandidatoRepository repository;

    @Override
    public List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                     Long afterId, int limite) {
        return repository.findCandidatos(desde, hasta, tipoPagoMinimo, afterId, limite);
    }
}
