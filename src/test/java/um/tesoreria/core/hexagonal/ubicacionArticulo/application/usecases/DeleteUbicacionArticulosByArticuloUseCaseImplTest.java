package um.tesoreria.core.hexagonal.ubicacionArticulo.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.ubicacionArticulo.application.exception.UbicacionArticuloConflictException;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloEstado;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.out.RegistroHistorialUbicacionArticuloPort;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.out.UbicacionArticuloRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DeleteUbicacionArticulosByArticuloUseCaseImplTest {

    private final UbicacionArticuloRepository repository = mock(UbicacionArticuloRepository.class);
    private final RegistroHistorialUbicacionArticuloPort historial = mock(RegistroHistorialUbicacionArticuloPort.class);
    private final DeleteUbicacionArticulosByArticuloUseCaseImpl useCase = new DeleteUbicacionArticulosByArticuloUseCaseImpl(repository, historial);

    @Test
    void devuelveLosVinculosBorrados() {
        var borrados = List.of(UbicacionArticulo.builder().ubicacionArticuloId(1L).ubicacionId(3).articuloId(5L).build());
        when(repository.deleteAllByArticuloId(5L)).thenReturn(borrados);

        assertThat(useCase.deleteByArticuloId(5L)).isEqualTo(borrados);
    }

    @Test
    void cadaVinculoBorrado_registraSuBaja() {
        when(repository.deleteAllByArticuloId(5L)).thenReturn(List.of(
                UbicacionArticulo.builder().ubicacionArticuloId(1L).ubicacionId(3).articuloId(5L).numeroCuenta(new BigDecimal("51010000")).build(),
                UbicacionArticulo.builder().ubicacionArticuloId(2L).ubicacionId(4).articuloId(5L).build()));

        useCase.deleteByArticuloId(5L);

        verify(historial).registrarBaja("ubicacion_articulo", "3:5", new UbicacionArticuloEstado(1L, 3, 5L, new BigDecimal("51010000")));
        verify(historial).registrarBaja("ubicacion_articulo", "4:5", new UbicacionArticuloEstado(2L, 4, 5L, null));
    }

    @Test
    void sinVinculos_noRegistra() {
        when(repository.deleteAllByArticuloId(5L)).thenReturn(List.of());

        useCase.deleteByArticuloId(5L);

        verifyNoInteractions(historial);
    }

    @Test
    void eliminarPorArticulo_informaExito() {
        when(repository.deleteAllByArticuloId(5L)).thenReturn(List.of());

        var resultado = useCase.eliminarPorArticulo(5L);

        assertThat(resultado.eliminado()).isTrue();
        assertThat(resultado.reintentable()).isFalse();
        assertThat(resultado.bloqueado()).isFalse();
    }

    @Test
    void eliminarPorArticulo_informaConflictoYReintento() {
        when(repository.deleteAllByArticuloId(5L))
                .thenThrow(new UbicacionArticuloConflictException(true, "interbloqueo"))
                .thenThrow(UbicacionArticuloConflictException.bloqueado("espera vencida"));

        var interbloqueo = useCase.eliminarPorArticulo(5L);
        assertThat(interbloqueo.eliminado()).isFalse();
        assertThat(interbloqueo.reintentable()).isTrue();
        assertThat(interbloqueo.bloqueado()).isFalse();

        var bloqueado = useCase.eliminarPorArticulo(5L);
        assertThat(bloqueado.eliminado()).isFalse();
        assertThat(bloqueado.reintentable()).isFalse();
        assertThat(bloqueado.bloqueado()).isTrue();
    }

}
