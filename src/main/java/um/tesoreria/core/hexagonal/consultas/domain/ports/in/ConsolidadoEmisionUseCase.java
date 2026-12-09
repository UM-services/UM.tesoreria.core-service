package um.tesoreria.core.hexagonal.consultas.domain.ports.in;

import um.tesoreria.core.hexagonal.consultas.domain.model.ConsolidadoEmisionChequera;

import java.util.List;

/**
 * Consolida la emisión de chequeras de un período por facultad, lectivo, tipo y sede.
 */
public interface ConsolidadoEmisionUseCase {

    List<ConsolidadoEmisionChequera> consolidar(Integer anho, Integer mes, Integer plazo);

}
