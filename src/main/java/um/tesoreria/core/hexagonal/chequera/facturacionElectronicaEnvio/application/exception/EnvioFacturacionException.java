package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception;

public class EnvioFacturacionException extends RuntimeException {

    public EnvioFacturacionException(String message) {
        super(message);
    }
}
