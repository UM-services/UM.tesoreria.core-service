package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception;

public class FacturacionElectronicaAutomaticaException extends RuntimeException {

    public FacturacionElectronicaAutomaticaException(String message) {
        super(message);
    }

    public FacturacionElectronicaAutomaticaException(String message, Throwable cause) {
        super(message, cause);
    }
}
