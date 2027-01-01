package um.tesoreria.core.hexagonal.dependencias.facultad.application.exception;

public class FacultadException extends RuntimeException {
    public FacultadException(Integer facultadId) {
        super("Cannot find Facultad " + facultadId);
    }
}
