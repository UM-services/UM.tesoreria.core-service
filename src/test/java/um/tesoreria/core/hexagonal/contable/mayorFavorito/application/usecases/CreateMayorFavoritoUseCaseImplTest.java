package um.tesoreria.core.hexagonal.contable.mayorFavorito.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoDuplicadoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.out.MayorFavoritoRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CreateMayorFavoritoUseCaseImplTest {

    private static final long CAJA = 11101010001L;
    private static final long BANCO = 11102020002L;

    @Mock
    private MayorFavoritoRepository repository;

    private CreateMayorFavoritoUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateMayorFavoritoUseCaseImpl(repository);
        when(repository.existsByUsuarioIdAndNombre(any(), any())).thenReturn(false);
        when(repository.save(any())).thenAnswer(invocation -> {
            MayorFavorito favorito = invocation.getArgument(0);
            favorito.setFavoritoId(7L);
            return favorito;
        });
    }

    @Test
    void guardaElFavoritoDelUsuarioConElNombreSinEspaciosYLasCuentasEnOrden() {
        MayorFavorito creado = useCase.crear(5L, "  Disponibilidades  ", List.of(BANCO, CAJA));

        ArgumentCaptor<MayorFavorito> guardado = ArgumentCaptor.forClass(MayorFavorito.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getUsuarioId()).isEqualTo(5L);
        assertThat(guardado.getValue().getNombre()).isEqualTo("Disponibilidades");
        assertThat(guardado.getValue().getCuentas()).containsExactly(BANCO, CAJA);
        assertThat(creado.getFavoritoId()).isEqualTo(7L);
    }

    @Test
    void quitaLasCuentasRepetidasConservandoElOrden() {
        useCase.crear(5L, "Grupo", List.of(CAJA, BANCO, CAJA));

        ArgumentCaptor<MayorFavorito> guardado = ArgumentCaptor.forClass(MayorFavorito.class);
        verify(repository).save(guardado.capture());
        assertThat(guardado.getValue().getCuentas()).containsExactly(CAJA, BANCO);
    }

    @Test
    void rechazaUnNombreRepetidoDelMismoUsuario() {
        when(repository.existsByUsuarioIdAndNombre(5L, "Grupo")).thenReturn(true);

        assertThatThrownBy(() -> useCase.crear(5L, "Grupo", List.of(CAJA)))
                .isInstanceOf(MayorFavoritoDuplicadoException.class)
                .hasMessageContaining("Grupo");
        verify(repository, never()).save(any());
    }

    @Test
    void exigeElUsuario() {
        assertThatThrownBy(() -> useCase.crear(null, "Grupo", List.of(CAJA)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("usuario");
    }

    @Test
    void exigeUnNombre() {
        assertThatThrownBy(() -> useCase.crear(5L, "   ", List.of(CAJA)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nombre");
        assertThatThrownBy(() -> useCase.crear(5L, null, List.of(CAJA)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void elNombreNoPuedeSuperarLos80Caracteres() {
        assertThatThrownBy(() -> useCase.crear(5L, "x".repeat(81), List.of(CAJA)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("80");
        useCase.crear(5L, "x".repeat(80), List.of(CAJA));
        verify(repository).save(any());
    }

    @Test
    void exigeAlMenosUnaCuenta() {
        assertThatThrownBy(() -> useCase.crear(5L, "Grupo", List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("cuenta");
        assertThatThrownBy(() -> useCase.crear(5L, "Grupo", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaCuentasQueNoTienen11Digitos() {
        assertThatThrownBy(() -> useCase.crear(5L, "Grupo", List.of(CAJA, 1234L)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1234");
        assertThatThrownBy(() -> useCase.crear(5L, "Grupo", List.of(123456789012L)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any());
    }
}