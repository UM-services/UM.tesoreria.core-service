package um.tesoreria.core.hexagonal.modulo.application.exception;


public class ModuloException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ModuloException(Integer moduloId) {
        super("Cannot find Modulo " + moduloId);
    }
}
