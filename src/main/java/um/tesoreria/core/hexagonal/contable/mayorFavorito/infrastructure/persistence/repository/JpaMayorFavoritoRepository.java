package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.persistence.entity.MayorFavoritoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaMayorFavoritoRepository extends JpaRepository<MayorFavoritoEntity, Long> {

    List<MayorFavoritoEntity> findByUsuarioIdOrderByNombreAsc(Long usuarioId);

    Optional<MayorFavoritoEntity> findByFavoritoIdAndUsuarioId(Long favoritoId, Long usuarioId);

    boolean existsByUsuarioIdAndNombreIgnoreCase(Long usuarioId, String nombre);
}