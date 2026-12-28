package um.tesoreria.core.hexagonal.usuarios.rol.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.permiso.domain.ports.in.GetAllPermisosUseCase;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.model.PermisoCatalogo;
import um.tesoreria.core.hexagonal.usuarios.rol.domain.ports.out.CatalogoPermisosGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CatalogoPermisosGatewayAdapter implements CatalogoPermisosGateway {

    private final GetAllPermisosUseCase getAllPermisosUseCase;

    @Override
    public List<PermisoCatalogo> findAll() {
        return getAllPermisosUseCase.getAllPermisos().stream()
                .map(permiso -> PermisoCatalogo.builder()
                        .permisoId(permiso.getPermisoId())
                        .aplicacion(permiso.getAplicacion())
                        .clave(permiso.getClave())
                        .build())
                .toList();
    }
}
