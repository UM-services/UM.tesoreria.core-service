package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception;

public class MayorFavoritoDuplicadoException extends RuntimeException {

    public MayorFavoritoDuplicadoException(String nombre) {
        super("Ya tenés un favorito llamado \"" + nombre + "\"");
    }
}