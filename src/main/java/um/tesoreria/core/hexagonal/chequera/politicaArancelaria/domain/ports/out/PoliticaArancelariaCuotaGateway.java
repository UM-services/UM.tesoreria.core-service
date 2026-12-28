package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** Acceso a cuotas (lectura, bloqueo, persistencia y código de barras) para la P.A. */
public interface PoliticaArancelariaCuotaGateway {

    Optional<PoliticaArancelariaCuota> findByUnique(Integer facultadId, Integer tipoChequeraId,
                                                    Long chequeraSerieId, Integer productoId,
                                                    Integer alternativaId, Integer cuotaId);

    Optional<PoliticaArancelariaCuota> findById(Long chequeraCuotaId);

    Optional<PoliticaArancelariaCuota> findByIdForUpdate(Long chequeraCuotaId);

    Optional<PoliticaArancelariaCuota> findCuotaActual(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, Integer productoId,
                                                       Integer alternativaId, OffsetDateTime fechaActual);

    List<PoliticaArancelariaCuota> findAllPoliticaBySeries(Integer facultadId, Integer tipoChequeraId,
                                                           List<Long> chequeraSerieIds, Integer alternativaId);

    void saveAll(List<PoliticaArancelariaCuota> cuotas);

    /** Calcula el código de barras y aplica sobre la cuota los ajustes de vencimientos que haga falta. */
    String calcularCodigoBarras(PoliticaArancelariaCuota cuota);
}
