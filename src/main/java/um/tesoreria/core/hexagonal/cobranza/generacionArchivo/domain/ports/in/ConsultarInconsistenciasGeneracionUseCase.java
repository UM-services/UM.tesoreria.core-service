package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.in;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.InconsistenciaGeneracion;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Consulta las inconsistencias de un período bajo el modelo enriquecido (código de barras,
 * importes, vencimientos y regla de importe original del legacy), sin necesidad de previsualizar
 * un canal.
 */
public interface ConsultarInconsistenciasGeneracionUseCase {

    List<InconsistenciaGeneracion> inconsistencias(OffsetDateTime desde, OffsetDateTime hasta);

}
