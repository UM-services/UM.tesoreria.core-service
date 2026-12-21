package um.tesoreria.core.hexagonal.consultas.domain.ports.out;

import um.tesoreria.core.hexagonal.consultas.domain.model.BajaReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ChequeraSerieReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.ClaseChequeraConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.LegajoConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.model.TipoChequeraConsulta;

import java.util.List;
import java.util.Map;

public interface ChequerasConsultasGateway {
    List<ChequeraSerieReporteConsulta> findSeriesByLectivoAndGeografica(Integer lectivoId, Integer geograficaId);

    List<ChequeraSerieReporteConsulta> findSeriesByLectivo(Integer lectivoId);

    List<BajaReporteConsulta> findBajasByLectivoAndGeografica(Integer lectivoId, Integer geograficaId);

    Map<String, String> findPersonaApellidoNombreByUnified(List<String> unifieds);

    Map<String, LegajoConsulta> findLegajosByUnified(List<String> unifieds);

    Map<Integer, String> findFacultadNombres();

    Map<Integer, TipoChequeraConsulta> findTiposChequera();

    Map<Integer, ClaseChequeraConsulta> findClasesChequera();

    Map<Integer, String> findGeograficaNombres();

    Map<Integer, String> findLectivoNombres();

    Map<String, String> findPlanNombres();

    Map<String, String> findCarreraNombres();
}
