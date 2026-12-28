package um.tesoreria.core.hexagonal.auth.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuthDatos;

@Component
public class UsuarioAuthMapper {

    public UsuarioAuth toDomainModel(UsuarioAuthDatos datos) {
        if (datos == null) return null;
        return UsuarioAuth.builder()
                .userId(datos.userId())
                .login(datos.login())
                .password(datos.password())
                .nombre(datos.nombre())
                .dependenciaId(datos.dependenciaId())
                .geograficaId(datos.geograficaId())
                .imprimeChequera(datos.imprimeChequera())
                .numeroOpManual(datos.numeroOpManual())
                .habilitaOpEliminacion(datos.habilitaOpEliminacion())
                .eliminaChequera(datos.eliminaChequera())
                .modificaChequera(datos.modificaChequera())
                .lastLog(datos.lastLog())
                .googleMail(datos.googleMail())
                .activo(datos.activo())
                .administrador(datos.administrador())
                .usuarioExterno(datos.usuarioExterno())
                .debeCambiarClave(datos.debeCambiarClave())
                .build();
    }
}
