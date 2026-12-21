package um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.PerfilAutoridadResumen;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.ReferenciaAutoridad;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.domain.model.UsuarioAutoridadResumen;

import java.util.Optional;

public interface CompraAutoridadUsuarioGateway {
    Optional<PerfilAutoridadResumen> findPerfil(Long autoridadPerfilId);

    Optional<ReferenciaAutoridad> findReferencia(Integer ejercicioId);

    Optional<UsuarioAutoridadResumen> findUsuario(Long userId);
}
