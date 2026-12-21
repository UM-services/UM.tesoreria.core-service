package um.tesoreria.core.hexagonal.cobranza.debitoTipo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.application.exception.DebitoTipoException;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model.DebitoTipo;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.in.GetDebitoTipoByIdUseCase;

@Service
@RequiredArgsConstructor
public class DebitoTipoService {

    private final GetDebitoTipoByIdUseCase getDebitoTipoByIdUseCase;

    public DebitoTipo findByDebitoTipoId(Integer debitoTipoId) {
        return getDebitoTipoByIdUseCase.getDebitoTipoById(debitoTipoId)
                .orElseThrow(() -> new DebitoTipoException(debitoTipoId));
    }
}
