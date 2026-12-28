package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraAltaResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;

import java.math.BigDecimal;
import java.util.List;

/** Consultas de series y altas que necesita la P.A. automática. */
public interface GetChequeraSeriePoliticaUseCase {

    List<ChequeraSerie> findPoliticaByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

    List<ChequeraAltaResumen> findAllAltasResumenByLectivoId(Integer lectivoId);
}
