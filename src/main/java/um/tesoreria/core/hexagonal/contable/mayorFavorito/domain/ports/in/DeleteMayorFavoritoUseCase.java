package um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in;

public interface DeleteMayorFavoritoUseCase {

    /** @throws um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoNoEncontradoException si no existe o es de otro usuario */
    void eliminar(Long usuarioId, Long favoritoId);
}