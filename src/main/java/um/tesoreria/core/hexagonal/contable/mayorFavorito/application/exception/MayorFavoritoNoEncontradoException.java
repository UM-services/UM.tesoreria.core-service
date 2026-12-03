package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception;

public class MayorFavoritoNoEncontradoException extends RuntimeException {

    public MayorFavoritoNoEncontradoException(Long favoritoId) {
        super("Favorito " + favoritoId + " no encontrado");
    }
}