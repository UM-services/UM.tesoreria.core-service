package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception;

public class FacturadorReciboException extends RuntimeException {

    public FacturadorReciboException(String message) {
        super(message);
    }

    public FacturadorReciboException(String message, Throwable cause) {
        super(message, cause);
    }
}
