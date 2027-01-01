package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieAltaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieIncompletaEmision;

import java.math.BigDecimal;
import java.util.List;

/** Acceso a las series de chequera que lee o escribe la emisión. */
public interface EmisionSerieGateway {

    List<SerieEmision> seriesByPersonaLectivo(BigDecimal personaId, Integer documentoId, Integer lectivoId);

    SerieEmision serieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    SerieEmision serieByChequeraId(Long chequeraId);

    SerieEmision crear(SerieEmision datos);

    SerieEmision actualizar(SerieEmision datos);

    List<SerieAltaEmision> altas(Integer lectivoId, Integer facultadId, Integer geograficaId);

    List<SerieIncompletaEmision> incompletas(Integer lectivoId, Integer facultadId, Integer geograficaId,
                                             Integer claseChequeraId);
}
