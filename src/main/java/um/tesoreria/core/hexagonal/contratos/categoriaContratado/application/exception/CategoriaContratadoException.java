package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.exception;


public class CategoriaContratadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CategoriaContratadoException(Integer categoriaId) {
        super("Cannot find CategoriaContratado " + categoriaId);
    }
}
