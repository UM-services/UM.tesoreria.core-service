package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception;

public class EnvioFacturacionConflictException extends EnvioFacturacionException {

    public EnvioFacturacionConflictException(String message) {
        super(message);
    }
}
