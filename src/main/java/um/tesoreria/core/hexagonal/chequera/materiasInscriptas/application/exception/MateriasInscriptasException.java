package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.application.exception;

public class MateriasInscriptasException extends RuntimeException {
    public MateriasInscriptasException(String message) {
        super(message);
    }

    public MateriasInscriptasException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
    }
}
