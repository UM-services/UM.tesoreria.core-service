package um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Puente temporal hacia servicios legacy que todavía no tienen slice propio (Spoter y
 * sincronización de carrera). La implementación vive en el legacy hasta migrar esos flujos.
 */
public interface LegacyChequeraGateway {

    void sincronizarCarreraAlumno(Integer facultadId, BigDecimal personaId, Integer documentoId);

    Optional<ChequeraSerieData> makeChequeraSpoter(SpoterDataData spoterData, Integer lectivoId, Integer cursoId);

}
