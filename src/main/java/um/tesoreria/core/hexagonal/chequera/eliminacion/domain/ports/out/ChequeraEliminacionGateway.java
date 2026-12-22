package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out;

public interface ChequeraEliminacionGateway {

    void desasignar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    boolean tienePagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void eliminar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId);
}
