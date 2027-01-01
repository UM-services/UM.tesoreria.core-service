package um.tesoreria.core.hexagonal.sistema.tipoImpresion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.application.exception.TipoImpresionException;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.model.TipoImpresion;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.ports.in.TipoImpresionUseCase;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.ports.out.TipoImpresionRepository;

@Service
@RequiredArgsConstructor
public class TipoImpresionService implements TipoImpresionUseCase {

    private final TipoImpresionRepository repository;

    @Override
    public TipoImpresion findByTipoImpresionId(Integer tipoImpresionId) {
        return repository.findByTipoImpresionId(tipoImpresionId)
                .orElseThrow(() -> new TipoImpresionException(tipoImpresionId));
    }

}
