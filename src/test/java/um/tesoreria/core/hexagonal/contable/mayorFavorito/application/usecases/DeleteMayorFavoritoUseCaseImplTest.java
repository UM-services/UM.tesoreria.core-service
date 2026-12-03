package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DeleteMayorFavoritoUseCaseImplTest {

    @Mock
    private MayorFavoritoRepository repository;

    private DeleteMayorFavoritoUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new DeleteMayorFavoritoUseCaseImpl(repository);
    }

    @Test
    void eliminaElFavoritoDelUsuario() {
        when(repository.findByIdAndUsuarioId(7L, 5L)).thenReturn(Optional.of(
                MayorFavorito.builder().favoritoId(7L).usuarioId(5L).nombre("Grupo")
                        .cuentas(List.of(11101010001L)).build()));

        useCase.eliminar(5L, 7L);

        verify(repository).deleteById(7L);
    }

    @Test
    void noEliminaElFavoritoDeOtroUsuarioNiUnoInexistente() {
        when(repository.findByIdAndUsuarioId(7L, 5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.eliminar(5L, 7L))
                .isInstanceOf(MayorFavoritoNoEncontradoException.class)
                .hasMessageContaining("7");
        verify(repository, never()).deleteById(7L);
    }

    @Test
    void exigeElUsuario() {
        assertThatThrownBy(() -> useCase.eliminar(null, 7L)).isInstanceOf(IllegalArgumentException.class);
    }
}