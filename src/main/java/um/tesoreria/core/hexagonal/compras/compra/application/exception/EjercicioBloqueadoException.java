package um.tesoreria.core.hexagonal.compras.compra.application.exception;

public class EjercicioBloqueadoException extends RuntimeException {

    public EjercicioBloqueadoException() {
        super("El ejercicio contable está bloqueado");
    }
}
