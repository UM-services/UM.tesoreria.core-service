package um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception;

public class ChequeraPagoReemplazoException extends RuntimeException {
    public ChequeraPagoReemplazoException(Long chequeraPagoReemplazoId) {
        super("Cannot find ChequeraPagoReemplazo " + chequeraPagoReemplazoId);
    }
}
