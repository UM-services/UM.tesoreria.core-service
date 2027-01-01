package um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadUsuario.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadPerfil.domain.model.CompraAutoridadPerfil;
import um.tesoreria.core.hexagonal.compras.pedidos.compraAutoridadPerfil.domain.ports.in.GetPerfilByIdUseCase;
import um.tesoreria.core.hexagonal.compras.pedidos.compraReferencia.domain.model.CompraReferencia;
import um.tesoreria.core.hexagonal.compras.pedidos.compraReferencia.domain.ports.in.GetReferenciaByEjercicioUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraAutoridadUsuarioGatewayAdapterTest {

    @Mock GetPerfilByIdUseCase getPerfilByIdUseCase;
    @Mock GetReferenciaByEjercicioUseCase getReferenciaByEjercicioUseCase;
    @Mock GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    @InjectMocks CompraAutoridadUsuarioGatewayAdapter adapter;

    @Test
    void mapeaPerfilReferenciaYUsuario() {
        when(getPerfilByIdUseCase.getById(5L)).thenReturn(Optional.of(CompraAutoridadPerfil.builder()
                .autoridadPerfilId(5L).multiplico(3).activo((byte) 1).build()));
        when(getReferenciaByEjercicioUseCase.getByEjercicioId(7)).thenReturn(Optional.of(CompraReferencia.builder()
                .ejercicioId(7).importe(new BigDecimal("1000")).build()));
        when(getUsuarioByIdUseCase.getUsuarioById(9L)).thenReturn(Optional.of(Usuario.builder()
                .userId(9L).login("juan").nombre("Juan").activo((byte) 1).build()));

        var perfil = adapter.findPerfil(5L).orElseThrow();
        var referencia = adapter.findReferencia(7).orElseThrow();
        var usuario = adapter.findUsuario(9L).orElseThrow();

        assertThat(perfil.multiplico()).isEqualTo(3);
        assertThat(perfil.activo()).isEqualTo((byte) 1);
        assertThat(referencia.importe()).isEqualByComparingTo("1000");
        assertThat(usuario.usuarioId()).isEqualTo(9);
        assertThat(usuario.login()).isEqualTo("juan");
    }
}
