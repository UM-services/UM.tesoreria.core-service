package um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception;

public class AsientoSueldosConflictoException extends RuntimeException {
    public AsientoSueldosConflictoException(String message) {
        super(message);
    }
}
