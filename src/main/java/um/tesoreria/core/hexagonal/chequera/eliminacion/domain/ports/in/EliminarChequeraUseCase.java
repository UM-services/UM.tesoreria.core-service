package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in;

public interface EliminarChequeraUseCase {

    void eliminar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId);

}
