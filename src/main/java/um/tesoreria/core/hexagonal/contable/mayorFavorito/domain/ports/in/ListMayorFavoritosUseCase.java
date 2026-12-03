package um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;

import java.util.List;

public interface ListMayorFavoritosUseCase {

    List<MayorFavorito> listar(Long usuarioId);
}