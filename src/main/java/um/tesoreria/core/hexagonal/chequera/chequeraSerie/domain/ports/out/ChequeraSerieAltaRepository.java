package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraAltaResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAlta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAltaFull;

import java.util.List;

public interface ChequeraSerieAltaRepository {
    List<ChequeraSerieAlta> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId,
                                                                           Integer geograficaId);
    List<ChequeraAltaResumen> findAllResumenByLectivoId(Integer lectivoId);
    List<ChequeraSerieAltaFull> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
            Integer lectivoId, Integer facultadId, Integer geograficaId, Integer tipoChequeraId);
}
