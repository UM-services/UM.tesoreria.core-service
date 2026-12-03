package um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;

import java.util.List;
import java.util.Optional;

public interface MayorFavoritoRepository {

    /** Favoritos del usuario ordenados por nombre. */
    List<MayorFavorito> findByUsuarioId(Long usuarioId);

    /** Sólo devuelve el favorito si es del usuario. */
    Optional<MayorFavorito> findByIdAndUsuarioId(Long favoritoId, Long usuarioId);

    /** Sin distinguir mayúsculas. */
    boolean existsByUsuarioIdAndNombre(Long usuarioId, String nombre);

    MayorFavorito save(MayorFavorito favorito);

    void deleteById(Long favoritoId);
}