package um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception;

public class ChequeraSerieReemplazoException extends RuntimeException {
    public ChequeraSerieReemplazoException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("Cannot find ChequeraSerieReemplazo " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
    }
}
