package um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.ports.out;

import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.model.TipoImpresion;

import java.util.Optional;

public interface TipoImpresionRepository {

    Optional<TipoImpresion> findByTipoImpresionId(Integer tipoImpresionId);

}
