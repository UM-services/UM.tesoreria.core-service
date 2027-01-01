package um.tesoreria.core.hexagonal.usuarios.usuario.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.usuarios.usuario.infrastructure.persistence.entity.UsuarioEntity;

import java.util.List;

public interface JpaUsuarioRepositoryCustom {

    List<UsuarioEntity> findUsuariosBySearch(String texto);

    List<UsuarioEntity> findAllBySearch(String texto);

}
