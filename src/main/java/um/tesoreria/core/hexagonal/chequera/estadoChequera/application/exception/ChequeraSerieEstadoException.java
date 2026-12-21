package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception;

public class ChequeraSerieEstadoException extends RuntimeException {

    public ChequeraSerieEstadoException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
    }
}
