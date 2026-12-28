package um.tesoreria.core.hexagonal.compras.compra.application.exception;

public class AsientoConflictoException extends RuntimeException {

    public AsientoConflictoException(String message) {
        super(message);
    }
}
