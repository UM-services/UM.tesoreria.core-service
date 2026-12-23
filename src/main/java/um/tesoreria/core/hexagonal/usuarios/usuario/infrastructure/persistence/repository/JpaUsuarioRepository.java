/**
 * 
 */
package um.tesoreria.core.hexagonal.usuarios.usuario.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import um.tesoreria.core.hexagonal.usuarios.usuario.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author daniel
 *
 */
@Repository
public interface JpaUsuarioRepository extends JpaRepository<UsuarioEntity, Long>, JpaUsuarioRepositoryCustom {

	Optional<UsuarioEntity> findByPassword(String password);

	Optional<UsuarioEntity> findByLogin(String login);

	boolean existsByLoginIgnoreCase(String login);

	Optional<UsuarioEntity> findByUserId(Long userId);

	Optional<UsuarioEntity> findByGoogleMailAndActivo(String googleMail, Byte activo);
}
