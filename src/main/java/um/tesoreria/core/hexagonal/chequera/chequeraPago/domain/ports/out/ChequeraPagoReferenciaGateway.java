package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoTipoPago;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Referencias de otros slices que necesita {@code chequeraPago}: catálogo de tipo de pago y
 * producto, cuota (escalar y enriquecida) y recálculo de totales al marcar una cuota pagada.
 */
public interface ChequeraPagoReferenciaGateway {

    Map<Integer, ChequeraPagoTipoPago> findAllTiposPago();

    Map<Integer, ChequeraPagoProducto> findAllProductos();

    Optional<ChequeraPagoCuota> findCuotaEscalarById(Long chequeraCuotaId);

    Map<Long, ChequeraPagoCuota> findCuotasEscalaresByIds(List<Long> chequeraCuotaIds);

    Optional<ChequeraPagoCuota> findCuotaEnriquecidaById(Long chequeraCuotaId);

    Optional<ChequeraPagoCuota> findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                 Integer productoId, Integer alternativaId, Integer cuotaId);

    void actualizarCuotaPagada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                               Integer productoId, Integer alternativaId, Integer cuotaId, boolean pagado);

    boolean actualizarTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                            Integer productoId, Integer alternativaId);

}
