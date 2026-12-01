package um.tesoreria.core.repository;

import java.time.OffsetDateTime;
import java.util.List;

import um.tesoreria.core.model.view.ContratoEnvioResumen;

/**
 * Agregado de envíos de contratados (vista legacy {@code vw_contEnvios}) resuelto con
 * Criteria + proyección de tupla, sin SQL escrito a mano.
 */
public interface ContratoEnvioRepositoryCustom {

    List<ContratoEnvioResumen> findResumen(OffsetDateTime desde, OffsetDateTime hasta);
}
