package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadCatalogoGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioChequeraFacultadCatalogoGatewayAdapter implements UsuarioChequeraFacultadCatalogoGateway {

    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;

    @Override
    public Optional<UsuarioResumen> findUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId)
                .map(usuario -> UsuarioResumen.builder()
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
                        .build());
    }

    @Override
    public Optional<FacultadResumen> findFacultad(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> FacultadResumen.builder()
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
                        .build());
    }

    @Override
    public List<FacultadResumen> findAllFacultades() {
        return getAllFacultadesUseCase.getAll().stream()
                .map(facultad -> FacultadResumen.builder()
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
                        .build())
                .toList();
    }
}
