package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception;

public class TrabajoFacturacionNotFoundException extends FacturacionElectronicaAutomaticaException {

    public TrabajoFacturacionNotFoundException(String message) {
        super(message);
    }
}
