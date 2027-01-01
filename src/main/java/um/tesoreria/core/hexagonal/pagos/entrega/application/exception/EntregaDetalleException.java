package um.tesoreria.core.hexagonal.pagos.entrega.application.exception;

import java.text.MessageFormat;

public class EntregaDetalleException extends RuntimeException {

    public EntregaDetalleException(Long entregaDetalleId, String message) {
        super(MessageFormat.format("Cannot find EntregaDetalle {0} - {1}", message, entregaDetalleId));
    }
}
