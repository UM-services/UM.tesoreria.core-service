package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception;

public class HabilitacionDeudorException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public HabilitacionDeudorException(String message) {
        super(message);
    }
}
