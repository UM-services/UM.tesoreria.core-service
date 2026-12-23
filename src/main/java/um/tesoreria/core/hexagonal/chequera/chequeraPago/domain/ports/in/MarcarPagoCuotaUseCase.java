package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

public interface MarcarPagoCuotaUseCase {

    void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                    Integer productoId, Integer alternativaId, Integer cuotaId);
}
