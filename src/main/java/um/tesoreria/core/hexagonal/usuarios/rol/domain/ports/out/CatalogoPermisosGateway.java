package um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out;

import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.PermisoCatalogo;

import java.util.List;

public interface CatalogoPermisosGateway {
    List<PermisoCatalogo> findAll();
}
