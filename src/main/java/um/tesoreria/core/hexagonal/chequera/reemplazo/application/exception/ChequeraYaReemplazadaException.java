package um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception;

public class ChequeraYaReemplazadaException extends RuntimeException {

    public ChequeraYaReemplazadaException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("La chequera " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId
                + " ya tiene un reemplazo registrado");
    }

}
