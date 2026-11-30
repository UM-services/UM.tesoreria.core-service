package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

public interface ExistsPagosByChequeraUseCase {

    boolean existsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

}
