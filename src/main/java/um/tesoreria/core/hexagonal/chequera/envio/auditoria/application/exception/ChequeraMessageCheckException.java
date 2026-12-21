package um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.exception;

import java.util.UUID;

public class ChequeraMessageCheckException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ChequeraMessageCheckException(UUID chequeraMessageCheckId) {
        super("No se encontró el chequeraMessageCheckId: " + chequeraMessageCheckId);
    }

}
