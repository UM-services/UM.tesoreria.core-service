package um.tesoreria.core.hexagonal.academico.carrera.application.exception;


public class CarreraException extends RuntimeException {

    private static final long serialVersionUID = 5071966625881038143L;

    public CarreraException(Integer facultadId, Integer planId, Integer carreraId) {
        super("Cannot find Carrera " + facultadId + "/" + planId + "/" + carreraId);
    }

    public CarreraException(Long uniqueId) {
        super("Cannot find Carrera with uniqueId " + uniqueId);
    }

}
