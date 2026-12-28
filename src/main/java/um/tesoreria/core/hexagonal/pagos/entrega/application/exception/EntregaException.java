package um.tesoreria.core.hexagonal.pagos.entrega.application.exception;

import java.text.MessageFormat;

public class EntregaException extends RuntimeException {

    public EntregaException() {
        super("Entrega not found");
    }

    public EntregaException(Long entregaId) {
        super(MessageFormat.format("Cannot find Entrega {0}", entregaId));
    }
}
