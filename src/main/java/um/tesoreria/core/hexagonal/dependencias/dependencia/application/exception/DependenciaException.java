package um.tesoreria.core.hexagonal.dependencias.dependencia.application.exception;

public class DependenciaException extends RuntimeException {

    public DependenciaException(Integer dependenciaId) {
        super("Cannot find Dependencia " + dependenciaId);
    }

}
