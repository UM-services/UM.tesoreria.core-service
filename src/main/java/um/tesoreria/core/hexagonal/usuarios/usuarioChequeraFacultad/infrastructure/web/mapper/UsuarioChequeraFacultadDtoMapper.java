package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.dto.FacultadResumenResponse;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.dto.UsuarioChequeraFacultadRequest;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.dto.UsuarioChequeraFacultadResponse;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.dto.UsuarioResumenResponse;

@Component
public class UsuarioChequeraFacultadDtoMapper {

    public UsuarioChequeraFacultad toDomain(UsuarioChequeraFacultadRequest request) {
        if (request == null) return null;
        return UsuarioChequeraFacultad.builder()
                .userId(request.getUserId())
                .facultadId(request.getFacultadId())
                .build();
    }

    public UsuarioChequeraFacultadResponse toResponse(UsuarioChequeraFacultad domain) {
        if (domain == null) return null;
        return UsuarioChequeraFacultadResponse.builder()
                .usuarioChequeraFacultadId(domain.getUsuarioChequeraFacultadId())
                .userId(domain.getUserId())
                .facultadId(domain.getFacultadId())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .usuario(toUsuarioResponse(domain.getUsuario()))
                .facultad(toFacultadResponse(domain.getFacultad()))
                .build();
    }

    private UsuarioResumenResponse toUsuarioResponse(UsuarioResumen usuario) {
        if (usuario == null) return null;
        return UsuarioResumenResponse.builder()
                .userId(usuario.getUserId())
                .login(usuario.getLogin())
                .nombre(usuario.getNombre())
                .dependenciaId(usuario.getDependenciaId())
                .geograficaId(usuario.getGeograficaId())
                .imprimeChequera(usuario.getImprimeChequera())
                .numeroOpManual(usuario.getNumeroOpManual())
                .habilitaOpEliminacion(usuario.getHabilitaOpEliminacion())
                .eliminaChequera(usuario.getEliminaChequera())
                .modificaChequera(usuario.getModificaChequera())
                .lastLog(usuario.getLastLog())
                .googleMail(usuario.getGoogleMail())
                .activo(usuario.getActivo())
                .administrador(usuario.getAdministrador())
                .usuarioExterno(usuario.getUsuarioExterno())
                .debeCambiarClave(usuario.getDebeCambiarClave())
                .build();
    }

    private FacultadResumenResponse toFacultadResponse(FacultadResumen facultad) {
        if (facultad == null) return null;
        return FacultadResumenResponse.builder()
                .facultadId(facultad.getFacultadId())
                .nombre(facultad.getNombre())
                .codigoempresa(facultad.getCodigoempresa())
                .server(facultad.getServer())
                .dbadm(facultad.getDbadm())
                .dsn(facultad.getDsn())
                .cuentacontable(facultad.getCuentacontable())
                .apiserver(facultad.getApiserver())
                .apiport(facultad.getApiport())
                .guaraniResponsableAcademica(facultad.getGuaraniResponsableAcademica())
                .build();
    }
}
