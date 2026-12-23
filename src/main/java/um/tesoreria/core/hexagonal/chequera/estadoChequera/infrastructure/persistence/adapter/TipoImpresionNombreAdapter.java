package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.TipoImpresionNombrePort;
import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.ports.in.TipoImpresionUseCase;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TipoImpresionNombreAdapter implements TipoImpresionNombrePort {

    private final TipoImpresionUseCase tipoImpresionUseCase;

    @Override
    public Optional<String> findNombreByTipoImpresionId(Integer tipoImpresionId) {
        try {
            return Optional.of(tipoImpresionUseCase.findByTipoImpresionId(tipoImpresionId))
                    .map(tipoImpresion -> tipoImpresion.getNombre());
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

}
