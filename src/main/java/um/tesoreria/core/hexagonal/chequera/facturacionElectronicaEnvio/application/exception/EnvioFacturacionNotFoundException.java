package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception;

public class EnvioFacturacionNotFoundException extends EnvioFacturacionException {

    public EnvioFacturacionNotFoundException(String message) {
        super(message);
    }
}
