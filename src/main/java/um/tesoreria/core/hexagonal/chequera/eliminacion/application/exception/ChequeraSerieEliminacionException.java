package um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception;

public class ChequeraSerieEliminacionException extends RuntimeException {

    public ChequeraSerieEliminacionException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
    }
}
