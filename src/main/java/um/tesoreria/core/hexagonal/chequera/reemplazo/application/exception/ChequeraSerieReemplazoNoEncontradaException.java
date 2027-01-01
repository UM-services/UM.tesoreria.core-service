package um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception;

public class ChequeraSerieReemplazoNoEncontradaException extends RuntimeException {

    public ChequeraSerieReemplazoNoEncontradaException(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId) {
        super("Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
    }
}
