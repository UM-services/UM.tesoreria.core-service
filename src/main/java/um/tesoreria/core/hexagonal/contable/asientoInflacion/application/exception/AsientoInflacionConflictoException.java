package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception;

public class AsientoInflacionConflictoException extends RuntimeException {
    public AsientoInflacionConflictoException(String message) {
        super(message);
    }
}
