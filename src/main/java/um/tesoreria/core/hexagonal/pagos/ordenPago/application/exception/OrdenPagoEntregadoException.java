package um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception;

import java.text.MessageFormat;

public class OrdenPagoEntregadoException extends RuntimeException {
    private static final long serialVersionUID = -1182715332167047991L;

    public OrdenPagoEntregadoException(Long ordenPagoId) {
        super(MessageFormat.format("Cannot find OrdenPagoEntregado {0}", ordenPagoId));
    }
}
