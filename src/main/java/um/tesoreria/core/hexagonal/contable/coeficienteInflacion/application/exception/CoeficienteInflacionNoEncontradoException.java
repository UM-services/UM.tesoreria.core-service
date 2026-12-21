package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception;

public class CoeficienteInflacionNoEncontradoException extends RuntimeException {

    public CoeficienteInflacionNoEncontradoException(Integer anho, Integer mes) {
        super("No hay coeficiente de inflación cargado para " + mes + "/" + anho);
    }
}