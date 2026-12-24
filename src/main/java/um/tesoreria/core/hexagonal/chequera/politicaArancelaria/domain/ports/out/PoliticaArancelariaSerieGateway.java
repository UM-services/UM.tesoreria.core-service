package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaAltaResumen;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSerie;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Lectura de chequera series y padrón de altas que necesita la P.A. */
public interface PoliticaArancelariaSerieGateway {

    List<PoliticaArancelariaSerie> findPoliticaByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

    Optional<PoliticaArancelariaSerie> findByUnique(Integer facultadId, Integer tipoChequeraId,
                                                    Long chequeraSerieId);

    List<PoliticaArancelariaAltaResumen> findAllAltasResumenByLectivoId(Integer lectivoId);
}
