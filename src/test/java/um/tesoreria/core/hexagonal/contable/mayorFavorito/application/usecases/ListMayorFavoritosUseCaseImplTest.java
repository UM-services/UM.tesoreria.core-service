package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListMayorFavoritosUseCaseImplTest {

    @Mock
    private MayorFavoritoRepository repository;

    @Test
    void devuelveLosFavoritosDelUsuario() {
        MayorFavorito favorito = MayorFavorito.builder().favoritoId(1L).usuarioId(5L).nombre("A")
                .cuentas(List.of(11101010001L)).build();
        when(repository.findByUsuarioId(5L)).thenReturn(List.of(favorito));

        assertThat(new ListMayorFavoritosUseCaseImpl(repository).listar(5L)).containsExactly(favorito);
    }

    @Test
    void exigeElUsuario() {
        assertThatThrownBy(() -> new ListMayorFavoritosUseCaseImpl(repository).listar(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}