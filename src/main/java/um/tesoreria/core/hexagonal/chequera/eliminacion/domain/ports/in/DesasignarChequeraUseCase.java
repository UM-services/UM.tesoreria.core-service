package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in;

public interface DesasignarChequeraUseCase {

    void desasignar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

}
