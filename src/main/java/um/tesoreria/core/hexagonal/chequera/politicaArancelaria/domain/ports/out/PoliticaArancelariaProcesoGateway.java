package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContextoMercadoPago;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Set;

/** Datos de otros slices usados durante el procesamiento de una persona. */
public interface PoliticaArancelariaProcesoGateway {

    List<Integer> findDocumentosPorPersona(BigDecimal personaId);

    Set<String> findCuotaKeysBySeries(Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

    Set<Long> findChequeraIdsConBaja(List<Long> chequeraIds);

    boolean tieneBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Set<Long> findSeriesConBorradorAbierto(Integer facultadId, Collection<Long> chequeraSerieIds);

    Set<Long> marcarContextosPendientes(List<Long> chequeraCuotaIds);

    void guardarContextosPendientes(List<PoliticaArancelariaContextoMercadoPago> contextos);
}
