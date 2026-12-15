package um.tesoreria.core.configuration.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.usuarios.usuario.application.service.UsuarioService;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;

import java.util.Objects;

/**
 * Validación server-side de la sede para endpoints NUEVOS.
 *
 * <p>El usuario se resuelve con el header transitorio {@code X-User-Id} (el mismo
 * que usa el PEP de permisos). Se considera que puede operar sobre cualquier sede
 * cuando es administrador o cuando su {@code geograficaId} es 0/1 (central). En el
 * resto de los casos, la chequera/sede pedida debe coincidir con la del usuario.
 *
 * <p>Sólo se aplica a endpoints nuevos; los endpoints legacy conservan su
 * comportamiento para no romper a los consumidores existentes.
 */
@Component
@RequiredArgsConstructor
public class SedeAccessValidator {

    private final UsuarioService usuarioService;
    private final ChequeraSerieService chequeraSerieService;

    /**
     * Valida que el usuario pueda operar sobre la chequera y devuelve el usuario resuelto.
     */
    public Usuario validarChequera(Long userId, Integer facultadId, Integer tipoChequeraId,
                                   Long chequeraSerieId) {
        Usuario usuario = resolverUsuario(userId);
        if (!puedeOperarSobreCualquierSede(usuario)) {
            ChequeraSerie serie = chequeraSerieService.findByUnique(facultadId, tipoChequeraId,
                    chequeraSerieId);
            if (!Objects.equals(serie.getGeograficaId(), usuario.getGeograficaId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "La chequera pertenece a otra sede");
            }
        }
        return usuario;
    }

    /**
     * Valida que el usuario tenga alcance global (administrador o central) para reportes
     * que no filtran por sede.
     */
    public Usuario validarAlcanceGlobal(Long userId) {
        Usuario usuario = resolverUsuario(userId);
        if (!puedeOperarSobreCualquierSede(usuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Sólo usuarios centrales o administradores pueden acceder a este reporte");
        }
        return usuario;
    }

    /**
     * Valida que el usuario pueda operar sobre la sede indicada y devuelve el usuario resuelto.
     */
    public Usuario validarGeografica(Long userId, Integer geograficaId) {
        Usuario usuario = resolverUsuario(userId);
        if (!puedeOperarSobreCualquierSede(usuario)
                && !Objects.equals(geograficaId, usuario.getGeograficaId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puede operar sobre otra sede");
        }
        return usuario;
    }

    /**
     * Resuelve la sede efectiva de una consulta: un usuario que opera sobre cualquier sede
     * conserva la solicitada (null = todas); el resto queda acotado a su propia sede.
     */
    public Integer resolverGeografica(Long userId, Integer geograficaSolicitada) {
        Usuario usuario = resolverUsuario(userId);
        if (puedeOperarSobreCualquierSede(usuario)) {
            return geograficaSolicitada;
        }
        if (geograficaSolicitada != null
                && !Objects.equals(geograficaSolicitada, usuario.getGeograficaId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puede operar sobre otra sede");
        }
        return usuario.getGeograficaId();
    }

    private Usuario resolverUsuario(Long userId) {
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Falta identidad del usuario para validar la sede");
        }
        return usuarioService.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Usuario no encontrado"));
    }

    private boolean puedeOperarSobreCualquierSede(Usuario usuario) {
        boolean administrador = usuario.getAdministrador() != null && usuario.getAdministrador() == 1;
        boolean central = usuario.getGeograficaId() == null || usuario.getGeograficaId() <= 1;
        return administrador || central;
    }

}
