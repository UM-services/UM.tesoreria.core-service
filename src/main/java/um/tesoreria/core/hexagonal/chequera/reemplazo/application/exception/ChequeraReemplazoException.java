package um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception;

public class ChequeraReemplazoException extends RuntimeException {

    public ChequeraReemplazoException(Long chequeraReemplazoId) {
        super("No se encontró el reemplazo de chequera " + chequeraReemplazoId);
    }

    public ChequeraReemplazoException(String message) {
        super(message);
    }

}
