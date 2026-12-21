package um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.ports.in;

import um.tesoreria.core.hexagonal.sistema.tipoImpresion.domain.model.TipoImpresion;

public interface TipoImpresionUseCase {

    TipoImpresion findByTipoImpresionId(Integer tipoImpresionId);

}
