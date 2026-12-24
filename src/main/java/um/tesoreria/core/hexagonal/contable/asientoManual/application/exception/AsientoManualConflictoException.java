package um.tesoreria.core.hexagonal.contable.asientoManual.application.exception;

public class AsientoManualConflictoException extends RuntimeException {

    public AsientoManualConflictoException(String message) {
        super(message);
    }
}
