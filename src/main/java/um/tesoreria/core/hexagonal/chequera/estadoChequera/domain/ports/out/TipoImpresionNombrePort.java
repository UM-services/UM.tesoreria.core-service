package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out;

import java.util.Optional;

public interface TipoImpresionNombrePort {

    Optional<String> findNombreByTipoImpresionId(Integer tipoImpresionId);

}
