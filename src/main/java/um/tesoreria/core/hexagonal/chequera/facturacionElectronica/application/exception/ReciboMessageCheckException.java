package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception;

import java.util.UUID;

public class ReciboMessageCheckException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReciboMessageCheckException(UUID reciboMessageCheckId) {
        super("No se encontró el reciboMessageCheckId: " + reciboMessageCheckId);
    }

}
