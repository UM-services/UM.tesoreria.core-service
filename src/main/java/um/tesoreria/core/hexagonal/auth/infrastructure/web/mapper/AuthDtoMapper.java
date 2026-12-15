package um.tesoreria.core.hexagonal.auth.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.infrastructure.web.dto.LoginResponse;
import um.tesoreria.core.configuration.security.JwtTokenService;
import um.tesoreria.core.configuration.security.JwtTokenService.LoginToken;
import um.tesoreria.core.hexagonal.dependencias.geografica.application.service.GeograficaService;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;

@Component
@RequiredArgsConstructor
public class AuthDtoMapper {

    private final GeograficaService geograficaService;
    private final JwtTokenService jwtTokenService;

    public LoginResponse toResponse(UsuarioAuth domain) {
        if (domain == null) return null;
        LoginToken loginToken = jwtTokenService.generate(domain);
        return LoginResponse.builder()
                .token(loginToken.token())
                .userId(domain.getUserId())
                .login(domain.getLogin())
                .nombre(domain.getNombre())
                .dependenciaId(domain.getDependenciaId())
                .geograficaId(domain.getGeograficaId())
                .facultadId(loginToken.facultadId())
                .guaraniResponsableAcademica(loginToken.responsableAcademicaId())
                .sede(sede(domain.getGeograficaId()))
                .imprimeChequera(domain.getImprimeChequera())
                .numeroOpManual(domain.getNumeroOpManual())
                .habilitaOpEliminacion(domain.getHabilitaOpEliminacion())
                .eliminaChequera(domain.getEliminaChequera())
                .modificaChequera(domain.getModificaChequera())
                .administrador(domain.getAdministrador())
                .usuarioExterno(domain.getUsuarioExterno())
                .debeCambiarClave(domain.getDebeCambiarClave())
                .build();
    }

    private String sede(Integer geograficaId) {
        if (geograficaId == null) {
            return "Sede no encontrada";
        }
        try {
            return geograficaService.findByGeograficaId(geograficaId)
                    .map(Geografica::getNombre)
                    .orElse("Sede no encontrada");
        } catch (RuntimeException e) {
            return "Sede no encontrada";
        }
    }
}
