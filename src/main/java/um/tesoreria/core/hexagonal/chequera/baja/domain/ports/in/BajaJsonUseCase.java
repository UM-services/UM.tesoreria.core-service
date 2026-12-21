package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.baja.domain.model.Baja;

import java.util.Map;

/**
 * Representación JSON legacy de una baja (incluye las asociaciones EAGER que esperaban los
 * consumidores históricos). La implementación vive en infraestructura.
 */
public interface BajaJsonUseCase {

    Map<String, Object> findByUniqueJson(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Map<String, Object> toJson(Baja baja);

}
