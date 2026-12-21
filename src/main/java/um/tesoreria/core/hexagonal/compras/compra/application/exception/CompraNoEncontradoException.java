package um.tesoreria.core.hexagonal.compras.compra.application.exception;

public class CompraNoEncontradoException extends RuntimeException {

    public CompraNoEncontradoException(String message) {
        super(message);
    }
}
