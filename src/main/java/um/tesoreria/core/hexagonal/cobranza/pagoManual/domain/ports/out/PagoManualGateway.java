package um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.CuotaPagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManualNuevo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PagoManualGateway {
    Optional<CuotaPagoManual> findCuotaById(Long chequeraCuotaId);

    List<BigDecimal> findImportesByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                         Integer productoId, Integer alternativaId, Integer cuotaId);

    Integer nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                      Integer productoId, Integer alternativaId, Integer cuotaId);

    PagoManual createPago(PagoManualNuevo pago);

    Optional<PagoManual> findPagoById(Long chequeraPagoId);

    void deletePago(Long chequeraPagoId);

    void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                    Integer productoId, Integer alternativaId, Integer cuotaId);

    Integer findGeograficaIdByChequeraSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
