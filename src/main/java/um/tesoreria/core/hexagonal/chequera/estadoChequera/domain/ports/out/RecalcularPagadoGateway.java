package um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.RecalcularPagoEstado;

import java.util.List;

public interface RecalcularPagadoGateway {

    List<RecalcularPagoEstado> findPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                    Integer productoId, Integer alternativaId, Integer cuotaId);
}
