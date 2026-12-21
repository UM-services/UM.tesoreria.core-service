package um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.application.exception.CompraAutoridadUsuarioException;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.CompraAutoridadUsuarioAsignacion;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.LimiteAutorizacion;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.PerfilAutoridadResumen;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.in.AsignarAutoridadUsuarioUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.in.GetAsignacionesUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.in.GetPerfilIdsByUsuarioUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.in.QuitarAutoridadUsuarioUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.out.CompraAutoridadUsuarioGateway;

import java.math.BigDecimal;
import java.util.List;

/**
 * Fachada de la autoridad por monto.
 *
 * <p>La persistencia usuario ↔ perfil vive en este slice; los perfiles, la referencia del
 * ejercicio y los datos mínimos del usuario se resuelven por el gateway outbound sobre los
 * puertos públicos de sus slices dueños.</p>
 */
@Service
@RequiredArgsConstructor
public class CompraAutoridadUsuarioService {

    private final AsignarAutoridadUsuarioUseCase asignarAutoridadUsuarioUseCase;
    private final QuitarAutoridadUsuarioUseCase quitarAutoridadUsuarioUseCase;
    private final GetPerfilIdsByUsuarioUseCase getPerfilIdsByUsuarioUseCase;
    private final GetAsignacionesUseCase getAsignacionesUseCase;
    private final CompraAutoridadUsuarioGateway gateway;

    @Transactional
    public void asignar(Integer usuarioId, Long autoridadPerfilId) {
        if (usuarioId == null) {
            throw new CompraAutoridadUsuarioException("usuarioId es requerido");
        }
        if (autoridadPerfilId == null) {
            throw new CompraAutoridadUsuarioException("autoridadPerfilId es requerido");
        }
        gateway.findPerfil(autoridadPerfilId)
                .orElseThrow(() -> new CompraAutoridadUsuarioException(
                        "No existe el perfil de autoridad con id: " + autoridadPerfilId));
        asignarAutoridadUsuarioUseCase.asignar(usuarioId, autoridadPerfilId);
    }

    @Transactional
    public void quitar(Integer usuarioId, Long autoridadPerfilId) {
        if (usuarioId == null || autoridadPerfilId == null) {
            throw new CompraAutoridadUsuarioException("usuarioId y autoridadPerfilId son requeridos");
        }
        quitarAutoridadUsuarioUseCase.quitar(usuarioId, autoridadPerfilId);
    }

    public List<Long> getPerfilIds(Integer usuarioId) {
        return getPerfilIdsByUsuarioUseCase.getPerfilIds(usuarioId);
    }

    /**
     * Asignaciones usuario ↔ perfil con el nombre/login del usuario, para la pantalla de
     * administración de perfiles de autoridad.
     */
    public List<CompraAutoridadUsuarioAsignacion> getAsignaciones() {
        return getAsignacionesUseCase.getAsignaciones().stream()
                .map(asignacion -> {
                    var usuario = gateway.findUsuario(asignacion.usuarioId().longValue()).orElse(null);
                    return new CompraAutoridadUsuarioAsignacion(
                            asignacion.usuarioId(),
                            asignacion.autoridadPerfilId(),
                            usuario != null ? usuario.login() : null,
                            usuario != null ? usuario.nombre() : null,
                            usuario != null ? usuario.activo() : null);
                })
                .toList();
    }

    /**
     * Resuelve el límite efectivo del usuario para el ejercicio: {@code MAX(multiplico) × referencia}.
     * No lanza si el usuario no tiene autoridad: devuelve {@code tieneAutoridad = false} para que el
     * consumidor aplique fail-closed.
     */
    public LimiteAutorizacion getLimite(Integer usuarioId, Integer ejercicioId) {
        if (usuarioId == null) {
            throw new CompraAutoridadUsuarioException("usuarioId es requerido");
        }
        if (ejercicioId == null) {
            throw new CompraAutoridadUsuarioException("ejercicioId es requerido");
        }
        List<PerfilAutoridadResumen> perfiles = getPerfilIdsByUsuarioUseCase.getPerfilIds(usuarioId).stream()
                .map(gateway::findPerfil)
                .flatMap(java.util.Optional::stream)
                .filter(this::esActivo)
                .toList();
        if (perfiles.isEmpty()) {
            return new LimiteAutorizacion(usuarioId, ejercicioId, null, null,
                    BigDecimal.ZERO, false, false);
        }
        boolean ilimitado = perfiles.stream().anyMatch(perfil -> perfil.multiplico() == null);
        Integer multiplico = ilimitado ? null : perfiles.stream()
                .map(PerfilAutoridadResumen::multiplico)
                .max(Integer::compareTo)
                .orElse(null);
        BigDecimal referencia = gateway.findReferencia(ejercicioId)
                .map(ref -> ref.importe())
                .orElse(null);
        BigDecimal limite = (!ilimitado && referencia != null && multiplico != null)
                ? referencia.multiply(BigDecimal.valueOf(multiplico))
                : null;
        return new LimiteAutorizacion(usuarioId, ejercicioId, multiplico, referencia, limite, ilimitado, true);
    }

    private boolean esActivo(PerfilAutoridadResumen perfil) {
        return perfil.activo() != null && perfil.activo() == 1;
    }

}
