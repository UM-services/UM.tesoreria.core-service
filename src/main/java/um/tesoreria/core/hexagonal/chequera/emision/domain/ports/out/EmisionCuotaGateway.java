package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CuotaEmision;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** Cuotas reales, pagos y código de barras usados por la emisión. */
public interface EmisionCuotaGateway {

    List<CuotaEmision> cuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<CuotaEmision> cuotasBySerieAlternativa(Integer facultadId, Integer tipoChequeraId,
                                                Long chequeraSerieId, Integer alternativaId);

    List<CuotaEmision> guardar(List<CuotaEmision> cuotas);

    boolean esPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                     Integer productoId, Integer alternativaId, Integer cuotaId);

    void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                    Integer productoId, Integer alternativaId, Integer cuotaId);

    Optional<OffsetDateTime> fechaPagoOrdenCero(Integer facultadId, Integer tipoChequeraId,
                                                Long chequeraSerieId, Integer productoId,
                                                Integer alternativaId, Integer cuotaId);
}
