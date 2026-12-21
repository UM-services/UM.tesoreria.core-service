package um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadPerfil.domain.ports.in.GetPerfilByIdUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.PerfilAutoridadResumen;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.ReferenciaAutoridad;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.UsuarioAutoridadResumen;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.out.CompraAutoridadUsuarioGateway;
import um.tesoreria.core.hexagonal.compras.pedidos.compraReferencia.domain.ports.in.GetReferenciaByEjercicioUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompraAutoridadUsuarioGatewayAdapter implements CompraAutoridadUsuarioGateway {

    private final GetPerfilByIdUseCase getPerfilByIdUseCase;
    private final GetReferenciaByEjercicioUseCase getReferenciaByEjercicioUseCase;
    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;

    @Override
    public Optional<PerfilAutoridadResumen> findPerfil(Long autoridadPerfilId) {
        return getPerfilByIdUseCase.getById(autoridadPerfilId)
                .map(perfil -> new PerfilAutoridadResumen(perfil.getAutoridadPerfilId(),
                        perfil.getMultiplico(), perfil.getActivo()));
    }

    @Override
    public Optional<ReferenciaAutoridad> findReferencia(Integer ejercicioId) {
        return getReferenciaByEjercicioUseCase.getByEjercicioId(ejercicioId)
                .map(referencia -> new ReferenciaAutoridad(referencia.getEjercicioId(),
                        referencia.getImporte()));
    }

    @Override
    public Optional<UsuarioAutoridadResumen> findUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId)
                .map(usuario -> new UsuarioAutoridadResumen(usuario.getUserId().intValue(),
                        usuario.getLogin(), usuario.getNombre(), usuario.getActivo()));
    }
}
