package um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;

import java.util.List;

public interface CreateMayorFavoritoUseCase {

    /**
     * @throws IllegalArgumentException si falta el usuario o el nombre es inválido o las cuentas no son válidas
     * @throws um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoDuplicadoException si el usuario ya tiene uno con ese nombre
     */
    MayorFavorito crear(Long usuarioId, String nombre, List<Long> cuentas);
}